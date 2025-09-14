function Lb_MMSConvertAddress(pm_address, pm_record, pm_domestic) {
    let lv_out = null;
    let lv_plmnPos = pm_address.indexOf("/TYPE=PL");
    let lv_ampPos = pm_address.indexOf("@");
    let lv_plusPos = pm_address.indexOf("+");
    let lv_plus1Pos = pm_address.indexOf("+1");
    let lv_00Pos = pm_address.indexOf("00");
    let lv_011Pos = pm_address.indexOf("+011");
    if (pm_domestic === "Y") {
        // Domestic
        if (lv_plmnPos !== -1 && lv_plus1Pos !== -1) {
            // kill +1 prefix (better length than old code, not always 10)
            lv_out = pm_address.substring(2, lv_plmnPos - 2);
        } else if (lv_plmnPos !== -1 && lv_plusPos !== -1 && lv_plus1Pos === -1) {
            // for + but not +1, kill + and prefix w 011 if not already
            lv_out = pm_address.substring(1, lv_plmnPos - 1);
            if (lv_011Pos === -1) {
                lv_out = "011" + lv_out;
            }
        } else if (lv_plmnPos !== -1 && lv_plusPos === -1) {
            // trim off /TYPE=PL*
            lv_out = pm_address.substring(0, lv_plmnPos);
        } else {
            // use as is
            lv_out = pm_address;
        }
    } else {
        // Non-domestic
        if (lv_00Pos === -1) {
            lv_00Pos = -1;
        }
        let lv_short_code = lv_plmnPos !== -1 ? Lb_MMSIsShortCode(pm_address.substring(0, lv_plmnPos)) : 0;
        if (lv_plmnPos !== -1 && lv_short_code === 1) {
            // use shortcode # as is
            lv_out = pm_address.substring(0, lv_plmnPos);
        } else if (lv_plmnPos !== -1 && lv_plus1Pos !== -1) {
            // kill +1 prefix
            lv_out = pm_address.substring(2, lv_plmnPos - 2);
        } else if (lv_plmnPos !== -1 && lv_00Pos === 0 && pm_record === "Daddr") {
            // kill 00 prefix and ALWAYS prefix w 011
            lv_out = pm_address.substring(2, lv_plmnPos - 2);
            lv_out = "011" + lv_out;
        } else if (lv_plmnPos !== -1 && lv_plusPos !== -1 && lv_plus1Pos === -1) {
            // kill + and prefix with 011 if not already
            lv_out = pm_address.substring(1, lv_plmnPos - 1);
            if (lv_011Pos === -1) {
                lv_out = "011" + lv_out;
            }
        } else if (lv_plmnPos !== -1 && lv_plusPos === -1 && pm_record === "Oaddr") {
            // trim off /TYPE=PL*
            lv_out = pm_address.substring(0, lv_plmnPos);
        } else if (lv_plmnPos !== -1 && lv_plusPos === -1 && pm_record === "Daddr") {
            // trim off /TYPE=PL* and prefix with 100 if no @ char
            lv_out = pm_address.substring(0, lv_plmnPos);
            if (lv_ampPos === -1) {
                lv_out = "011" + lv_out;
            }
        } else {
            // use as is
            lv_out = pm_address;
        }
    }
    // remove any leading plus that falls through
    return lv_out.replace(/^\+/, "");
}

let pm_record = "Oaddr";
let lv_OADDR_FinalMap = {};

if (pm_record === "Oaddr") {
    if (typeof pm_record === "string" && pm_record.length > 0) {
        lv_OADDR_FinalMap.mSISDN = pm_record;
    } else {
        let lv_eMail = pm_record.length > 0 ? pm_record : null;
        if (lv_eMail) {
            if (lv_eMail.indexOf("@") === -1) {
                lv_OADDR_FinalMap.eMail_address = lv_eMail.substring(0, sp_enablerMaxSizeOaddr);
            } else {
                lv_OADDR_FinalMap.eMail_address = lv_eMail.substring(0, sp_enablerMaxSizeOaddr - 1) + "@";
            }
        } else {
            lv_OADDR_FinalMap.mSISDN = "00000000000000000000";
        }
    }
}

let lv_OADDR_Final = [lv_OADDR_FinalMap];


set pm_record(Oaddr)           [Lb_ConvertAddress $lv_record(OADDR) "Oaddr" $lv_record(DOMESTIC)]
set pm_record(Daddr)           [Lb_ConvertAddress $lv_record(DADDR) "Daddr" $lv_record(DOMESTIC)]

set pm_record(eMailOaddr) $null
set pm_record(eMailDaddr) $null

---------------------------------------------------------------------------
if {[string isdigit $pm_record(Oaddr)] && [strlen $pm_record(Oaddr)]}{
    set lv_OADDR_FinalMap(mSISDN)                   $pm_record(Oaddr)
}else{
    # WR3779537, PID309661a UP2.0 Messaging
    if {[strlen $pm_record(Oaddr)]}{
        local lv_eMail $pm_record(Oaddr)
    }else{
        local lv_eMail $pm_record(eMailOaddr)
    }
    if {[strlen $lv_eMail]}{
        if {![null [strfindsub $lv_eMail "@"]]}{
            set lv_OADDR_FinalMap(eMail_address)    [strsub $lv_eMail 0 $sp_enablerMaxSizeOaddr]
        }else{
            set lv_OADDR_FinalMap(eMail_address)    [strcat [strsub $lv_eMail 0 [expr $sp_enablerMaxSizeOaddr - 1]] "@"]
        }
    }else{
        # Default
        set lv_OADDR_FinalMap(mSISDN)               "00000000000000000000"
    }
}
set lv_OADDR_Final(0)                               $lv_OADDR_FinalMap
var result = Java.type('com.openet.odf.streamer.impl.builtin.TimeManipulationBuiltIn')

function getDate() {
    return result.getDate();
}

function getLocalTime() {
    return result.getLocalTime();
}

function getLocalMkTime(date) {
    return result.getLocalMkTime(date);
}

function getLocalMkTimeWithInput(date,input) {
    return result.getLocalMkTime(date,input)
}

function getLocalMkTimeWithTimeZone(date,time,timezone) {
    return result.getLocalMkTime(date,time,timezone)
}

function getGMDate() {
    return result.getGMDate();
}

function getGMTime() {
    return result.getGMTime();
}

function getUnixTime() {
    return result.getUnixTime();
}

function strfTime(seconds){
    return result.strfTime(seconds);
}

function getTimeOfDay() {
    return result.getTimeOfDay();
}

function setTimeZone(timezone) {
    return result.setTimeZone(timezone);
}

function date2julday(date) {
    return result.date2julday(date);
}

function julday2date(days) {
    return result.julday2date(days);
}

function addSeconds(amaTime,secs) {
    return result.addSeconds(amaTime,secs);
}

function epoch2Time(seconds) {
    return result.epoch2Time(seconds);
}

function time2Epoch(amaTime) {
    return result.time2Epoch(amaTime);
}

function timeDiff(inputTime,inputTime2) {
    return result.timeDiff(inputTime,inputTime2)
}
var result = Java.type('com.openet.odf.streamer.impl.builtin.BuiltIn')

function getEmail(fullname, email) {
    return fullname + email
}

function appendSuffix(input, suffix){
    return input + suffix
}

function padPhoneNumber(input, size, pad){
    return result.leftPadding(input, size, pad)
}

function cutPrefix(prefix, string, optionalflag){
    return result.cutPrefix(prefix, string, optionalflag)
}

function strCat(string, strings){
    return result.strCat(string, strings)
}

function strEq(string1, string2){
    return result.strEq(string1, string2)
}

function strFindSub(string1, string2){
    return result.strFindSub(string1, string2)
}

function stripLPad(string, leftPadChar){
    return result.stripLPad(string, leftPadChar)
}

function stripRPad(string, rightPadChar){
    return result.stripRPad(string, rightPadChar)
}

function strLen(string) {
	return (string != null) ? result.strLen(string) : null;
}


function strPad(string,padChar,times){
    return result.strPad(string,padChar,times)
}

function strLPad(string,padChar,times){
    return result.strLPad(string,padChar,times)
}

function strSub(string,index,length){
    return result.strSub(string,index,length)
}

function swab(string,pad){
    return result.swab(string,pad)
}

function xlatStr(input,translate) {
    return result.xlatStr(input,translate)
}

function isAlNum(input) {
    return result.isAlNum(input)
}

function isAlpha(input) {
    return result.isAlpha(input)
}

function isAscii(input) {
    return result.isAscii(input)
}

function isDigit(input) {
    return result.isDigit(input)
}

function isXDigit(input){
    return result.isXDigit(input)
}

function isPrint(input) {
    return (input != null) ? result.isPrint(input) : false;
}

function ord(input) {
    return result.ord(input)
}

function ascii(input){
    return result.ascii(input)
}

function toLower(input){
    return result.toLower(input)
}

function toUpper(input){
    return result.toUpper(input)
}

function isLower(input){
    return result.isLower(input)
}

function isUpper(input){
    return result.isUpper(input)
}

function customHex(input) {
    return result.hex(input)
}

function customHexStr(input) {
    return result.hexStr(input)
}

function customHexInt(input) {
    return result.hexInt(input)
}

function customNullCheck(input) {
    return result.isNull(input)
}
function setUsedContainer(contacts) {
	return contacts;
}
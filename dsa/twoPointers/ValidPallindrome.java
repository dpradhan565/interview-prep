/**
 * Problem Statement:
 * The task is to determine if a given string is a valid palindrome. A string is considered
 * a palindrome if it reads the same backward as forward after ignoring non-alphanumeric
 * characters and case differences. For example, "A man, a plan, a canal: Panama" is a valid
 * palindrome, while "race a car" is not.
 *
 * Intuition:
 * The solution uses the two-pointer technique to efficiently check for palindrome properties.
 * Two pointers, `left` and `right`, are initialized at the beginning and end of the string,
 * respectively. The algorithm skips non-alphanumeric characters and compares the characters
 * at the two pointers after converting them to lowercase. If all corresponding characters
 * match, the string is a palindrome; otherwise, it is not.
 *
 * Time Complexity:
 * The time complexity of this solution is O(n), where n is the length of the string. This is
 * because each character in the string is processed at most once as the two pointers traverse
 * the string from both ends.
 */
class ValidPallindrome {
	public static void main(String[] args) {
		boolean pallindrome = isPallindrome("abccba");
		System.out.println(pallindrome); // Output: true
	}

	public static boolean isPallindrome(String s) {
		int left = 0;
		int right = s.length() - 1;
		while (left <= right) {
			if (!isAlphaNumeric(s.charAt(left))) {
				left++;
				continue;
			}
			if (!isAlphaNumeric(s.charAt(right))) {
				right--;
				continue;
			}
			if (Character.toLowerCase(s.charAt(left)) != Character.toLowerCase(s.charAt(right))) {
				return false;
			}
			left++;
			right--;
		}
		return true;
	}

	public static boolean isAlphaNumeric(char c) {
		return (c >= '0' && c <= '9') || (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
	}
}
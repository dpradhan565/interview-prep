// Class to solve the "Best Time to Buy and Sell Stock" problem
class BuySellStock {

    public static void main(String[] args) {
        int[] prices = {7,1,5,3,6,4};
        int maximumProfit = maxProfit(prices) ;
        System.out.println(maximumProfit);
    }
    // Method to calculate the maximum profit from a single buy-sell transaction
    public static int maxProfit(int[] prices) {
        int profit = 0; // Variable to store the maximum profit found so far
        int buyingPrice = Integer.MAX_VALUE; // Initialize with the highest possible value to find the minimum price

        // Loop through each day's stock price
        for (int i = 0; i < prices.length; i++) {
            // If the current price is lower than the minimum price seen so far, update minPrice
            if (prices[i] < buyingPrice) {
                buyingPrice = prices[i];
            }
            // Otherwise, check if selling at the current price gives a better profit
            else if (prices[i] - buyingPrice > profit) {
                profit = prices[i] - buyingPrice; // Update maxProfit if the current profit is higher
            }
        }

        // Return the maximum profit found
        return profit;
    }
}

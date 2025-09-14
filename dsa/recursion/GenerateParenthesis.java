class GenerateParenthesis {
    public List<String> generateParenthesis(int n) {
        List<String> result = new ArrayList<>();
        generateDfs(0,0,"",result,n);
        return result;
    }
    public void generateDfs(int openCount,int closeCount,String answer,List<String> result, int n){
        if(openCount > n || closeCount>n || openCount<closeCount){
            return;
        }
        if(openCount == n && closeCount == n){
            result.add(answer);
            return;
        }
        generateDfs(openCount+1,closeCount,answer+"(",result,n);
        generateDfs(openCount,closeCount+1,answer+")",result,n);

    }
}
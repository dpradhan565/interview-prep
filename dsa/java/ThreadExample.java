class Mythread extends Thread{

public void run(){
    System.out.println("Mythread running");
}
}


class ThreadExample{
public static void main(String[] args) {
    Mythread thread1 = new Mythread();
    thread1.start();
}

}
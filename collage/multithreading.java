public class multithreading extends Thread{
    public void run(){
        System.out.println("thread is running");
    }
    public static void main(String []args){
        multithreading mt = new multithreading();
        mt.run();
    }
}
public class ImplementRunableInterface implements Runnable{
    public void run(){
        System.out.println("thread is running");
    }
    public static void main(String []args){
        ImplementRunableInterface im = new ImplementRunableInterface();
        Thread t= new Thread(im);
        t.start();
    }
}
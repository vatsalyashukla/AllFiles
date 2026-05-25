public class Main {
    public static void main(String[] args) {
        new B();
    }
}

class A {
    A() {
        print();
    }

    void print() {
        System.out.print('A');
    }
}

class B extends A {
    int x = 10;

    void print() {
        System.out.print(x + ' ');
    }
}
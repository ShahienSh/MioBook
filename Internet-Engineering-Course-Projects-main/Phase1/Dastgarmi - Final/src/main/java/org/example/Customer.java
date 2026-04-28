package org.example;

public class Customer {
    public int ssn;
    public String name;
    public String phone;
    public int age;

    public Customer(){

    }

    public Customer(int ssn, String name, String phone, int age) {
        this.ssn = ssn;
        this.name = name;
        this.phone = phone;
        this.age = age;
    }

    public int getSsn(){
        return ssn;
    }
    public String getName(){
        return name;
    }
    public int getAge(){
        return age;
    }
    public String getPhone(){
        return phone;
    }

    @Override
    public String toString() {
        return "Customer{" +
                "ssn=" + ssn +
                ", name='" + name + '\'' +
                ", phone='" + phone + '\'' +
                ", age=" + age +  // حذف نقل قول اضافی
                '}';
    }
}

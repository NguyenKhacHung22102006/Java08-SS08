package bai04;

import java.util.*;

// ================= OBSERVER =================
interface Observer {
    void update(int temperature);
}

interface Subject {
    void attach(Observer o);
    void detach(Observer o);
    void notifyObservers();
}

// ================= SUBJECT =================
class TemperatureSensor implements Subject {
    private List<Observer> observers = new ArrayList<>();
    private int temperature;

    public void setTemperature(int temperature) {
        this.temperature = temperature;
        System.out.println("Cảm biến: Nhiệt độ = " + temperature);
        notifyObservers();
    }

    @Override
    public void attach(Observer o) {
        observers.add(o);
        if (o instanceof Fan) {
            System.out.println("Quạt: Đã đăng ký nhận thông báo");
        } else if (o instanceof Humidifier) {
            System.out.println("Máy tạo ẩm: Đã đăng ký");
        }
    }

    @Override
    public void detach(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyObservers() {
        for (Observer o : observers) {
            o.update(temperature);
        }
    }
}

// ================= OBSERVERS =================
class Fan implements Observer {
    @Override
    public void update(int temperature) {
        if (temperature < 20) {
            System.out.println("Quạt: Nhiệt độ thấp, tự động TẮT");
        } else if (temperature <= 25) {
            System.out.println("Quạt: Nhiệt độ trung bình, chạy mức vừa");
        } else {
            System.out.println("Quạt: Nhiệt độ cao, chạy tốc độ mạnh");
        }
    }
}

class Humidifier implements Observer {
    @Override
    public void update(int temperature) {
        System.out.println("Máy tạo ẩm: Điều chỉnh độ ẩm cho nhiệt độ " + temperature);
    }
}

// ================= MAIN =================
public class SmartHomeSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        TemperatureSensor sensor = new TemperatureSensor();
        Fan fan = new Fan();
        Humidifier humidifier = new Humidifier();

        while (true) {
            System.out.println("\n===== MENU =====");
            System.out.println("1. Đăng ký thiết bị");
            System.out.println("2. Set nhiệt độ");
            System.out.println("3. Thoát");
            System.out.print("Chọn: ");

            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.println("1. Quạt\n2. Máy tạo ẩm");
                    int type = sc.nextInt();
                    if (type == 1) {
                        sensor.attach(fan);
                    } else if (type == 2) {
                        sensor.attach(humidifier);
                    } else {
                        System.out.println("Sai lựa chọn!");
                    }
                    break;

                case 2:
                    System.out.print("Nhập nhiệt độ: ");
                    int temp = sc.nextInt();
                    sensor.setTemperature(temp);
                    break;

                case 3:
                    System.out.println("Thoát chương trình.");
                    return;

                default:
                    System.out.println("Sai lựa chọn!");
            }
        }
    }
}

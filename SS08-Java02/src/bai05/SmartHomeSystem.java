package bai05;

import java.util.*;

// ================= RECEIVERS =================
class Light {
    private boolean isOn = true;
    public void off() { isOn = false; System.out.println("Đèn: Tắt"); }
    public String status() { return isOn ? "Bật" : "Tắt"; }
}

class Fan implements Observer {
    private String speed = "Tắt"; // Tắt | Thấp | Vừa | Mạnh

    public void low() { speed = "Thấp"; System.out.println("Quạt: Chạy tốc độ thấp"); }
    public void off() { speed = "Tắt"; System.out.println("Quạt: Tắt"); }
    public void medium() { speed = "Vừa"; System.out.println("Quạt: Chạy mức vừa"); }
    public void high() { speed = "Mạnh"; System.out.println("Quạt: Chạy tốc độ mạnh"); }

    @Override
    public void update(int temperature) {
        if (temperature < 20) {
            off();
            System.out.println("Quạt: Nhiệt độ thấp, tự động TẮT");
        } else if (temperature <= 25) {
            medium();
            System.out.println("Quạt: Nhiệt độ trung bình, chạy mức vừa");
        } else if (temperature <= 30) {
            low(); // trong sleep mode thường ưu tiên êm
            System.out.println("Quạt: Nhiệt độ hơi cao, duy trì mức thấp");
        } else {
            high();
            System.out.println("Quạt: Nhiệt độ cao, chạy tốc độ mạnh");
        }
    }

    public String status() { return speed; }
}

class AirConditioner implements Observer {
    private int temperature = 25;

    public void setTemperature(int t) { this.temperature = t; System.out.println("Điều hòa: Nhiệt độ = " + t); }
    public int getTemperature() { return temperature; }

    @Override
    public void update(int temperature) {
        // Giữ setpoint 28 trong sleep; có thể bổ sung logic adaptive nếu muốn
        if (temperature > 30) {
            System.out.println("Điều hòa: Nhiệt độ = " + this.temperature + " (duy trì setpoint)");
        }
    }
}

// ================= OBSERVER =================
interface Observer {
    void update(int temperature);
}

interface Subject {
    void attach(Observer o);
    void detach(Observer o);
    void notifyObservers();
}

class TemperatureSensor implements Subject {
    private List<Observer> observers = new ArrayList<>();
    private int temperature;

    public void setTemperature(int t) {
        this.temperature = t;
        System.out.println("Cảm biến: Nhiệt độ = " + t);
        notifyObservers();
    }

    @Override public void attach(Observer o) { observers.add(o); }
    @Override public void detach(Observer o) { observers.remove(o); }
    @Override public void notifyObservers() { for (Observer o : observers) o.update(temperature); }
}

// ================= COMMAND =================
interface Command { void execute(); }

class LightOffCommand implements Command {
    private Light light;
    public LightOffCommand(Light l) { this.light = l; }
    public void execute() { System.out.println("SleepMode: Tắt đèn"); light.off(); }
}

class ACSetTempCommand implements Command {
    private AirConditioner ac; private int temp;
    public ACSetTempCommand(AirConditioner ac, int t) { this.ac = ac; this.temp = t; }
    public void execute() { System.out.println("SleepMode: Điều hòa set " + temp + "°C"); ac.setTemperature(temp); }
}

class FanLowCommand implements Command {
    private Fan fan;
    public FanLowCommand(Fan f) { this.fan = f; }
    public void execute() { System.out.println("SleepMode: Quạt tốc độ thấp"); fan.low(); }
}

// Macro Command
class SleepModeCommand implements Command {
    private List<Command> commands = new ArrayList<>();
    public SleepModeCommand(Command... cmds) { commands.addAll(Arrays.asList(cmds)); }
    public void execute() {
        for (Command c : commands) c.execute();
    }
}

// ================= MAIN =================
public class SmartHomeSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Light light = new Light();
        Fan fan = new Fan();
        AirConditioner ac = new AirConditioner();
        TemperatureSensor sensor = new TemperatureSensor();

        // đăng ký observer
        sensor.attach(fan);
        sensor.attach(ac);

        // tạo macro command SleepMode
        Command sleep = new SleepModeCommand(
                new LightOffCommand(light),
                new ACSetTempCommand(ac, 28),
                new FanLowCommand(fan)
        );

        while (true) {
            System.out.println("\n===== MENU =====");
            System.out.println("1. Kích hoạt chế độ ngủ");
            System.out.println("2. Thay đổi nhiệt độ");
            System.out.println("3. Xem trạng thái");
            System.out.println("4. Thoát");
            System.out.print("Chọn: ");

            int ch = sc.nextInt();
            switch (ch) {
                case 1:
                    sleep.execute();
                    break;
                case 2:
                    System.out.print("Nhập nhiệt độ: ");
                    int t = sc.nextInt();
                    sensor.setTemperature(t);
                    break;
                case 3:
                    System.out.println("Trạng thái -> Đèn: " + light.status() + ", Quạt: " + fan.status() + ", Điều hòa: " + ac.getTemperature() + "°C");
                    break;
                case 4:
                    System.out.println("Thoát.");
                    return;
                default:
                    System.out.println("Sai lựa chọn!");
            }
        }
    }
}

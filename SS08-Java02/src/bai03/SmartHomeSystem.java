package bai03;

import java.util.*;

// ================= RECEIVER =================
class Light {
    public void on() { System.out.println("Đèn: Bật"); }
    public void off() { System.out.println("Đèn: Tắt"); }
}

class Fan {
    public void on() { System.out.println("Quạt: Bật"); }
    public void off() { System.out.println("Quạt: Tắt"); }
}

class AirConditioner {
    private int temperature = 25;

    public void setTemperature(int temp) {
        this.temperature = temp;
        System.out.println("Điều hòa: Nhiệt độ = " + temp);
    }

    public int getTemperature() {
        return temperature;
    }
}

// ================= COMMAND =================
interface Command {
    void execute();
    void undo();
}

// Light Commands
class LightOnCommand implements Command {
    private Light light;

    public LightOnCommand(Light light) { this.light = light; }

    public void execute() { light.on(); }
    public void undo() { light.off(); }
}

class LightOffCommand implements Command {
    private Light light;

    public LightOffCommand(Light light) { this.light = light; }

    public void execute() { light.off(); }
    public void undo() { light.on(); }
}

// Fan Commands
class FanOnCommand implements Command {
    private Fan fan;

    public FanOnCommand(Fan fan) { this.fan = fan; }

    public void execute() { fan.on(); }
    public void undo() { fan.off(); }
}

class FanOffCommand implements Command {
    private Fan fan;

    public FanOffCommand(Fan fan) { this.fan = fan; }

    public void execute() { fan.off(); }
    public void undo() { fan.on(); }
}

// AC Command
class ACSetTemperatureCommand implements Command {
    private AirConditioner ac;
    private int newTemp;
    private int prevTemp;

    public ACSetTemperatureCommand(AirConditioner ac, int newTemp) {
        this.ac = ac;
        this.newTemp = newTemp;
    }

    public void execute() {
        prevTemp = ac.getTemperature();
        ac.setTemperature(newTemp);
    }

    public void undo() {
        ac.setTemperature(prevTemp);
        System.out.println("Undo: Điều hòa: Nhiệt độ = " + prevTemp);
    }
}

// ================= REMOTE =================
class RemoteControl {
    private Map<Integer, Command> buttons = new HashMap<>();
    private Stack<Command> history = new Stack<>();

    public void setCommand(int slot, Command command) {
        buttons.put(slot, command);
        System.out.println("Đã gán " + command.getClass().getSimpleName() + " cho nút " + slot);
    }

    public void pressButton(int slot) {
        Command cmd = buttons.get(slot);
        if (cmd != null) {
            cmd.execute();
            history.push(cmd);
        } else {
            System.out.println("Nút chưa được gán!");
        }
    }

    public void undo() {
        if (!history.isEmpty()) {
            Command cmd = history.pop();
            cmd.undo();
        } else {
            System.out.println("Không có lệnh để undo!");
        }
    }
}

// ================= MAIN =================
public class SmartHomeSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Light light = new Light();
        Fan fan = new Fan();
        AirConditioner ac = new AirConditioner();

        RemoteControl remote = new RemoteControl();

        while (true) {
            System.out.println("\n===== MENU =====");
            System.out.println("1. Gán nút");
            System.out.println("2. Nhấn nút");
            System.out.println("3. Undo");
            System.out.println("4. Thoát");
            System.out.print("Chọn: ");

            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.println("Chọn nút (số): ");
                    int slot = sc.nextInt();

                    System.out.println("1. Bật đèn\n2. Tắt đèn\n3. Bật quạt\n4. Tắt quạt\n5. Set điều hòa");
                    int type = sc.nextInt();

                    Command cmd = null;

                    switch (type) {
                        case 1: cmd = new LightOnCommand(light); break;
                        case 2: cmd = new LightOffCommand(light); break;
                        case 3: cmd = new FanOnCommand(fan); break;
                        case 4: cmd = new FanOffCommand(fan); break;
                        case 5:
                            System.out.print("Nhập nhiệt độ: ");
                            int temp = sc.nextInt();
                            cmd = new ACSetTemperatureCommand(ac, temp);
                            break;
                        default:
                            System.out.println("Sai lựa chọn!"); continue;
                    }

                    remote.setCommand(slot, cmd);
                    break;

                case 2:
                    System.out.print("Nhập nút: ");
                    int press = sc.nextInt();
                    remote.pressButton(press);
                    break;

                case 3:
                    remote.undo();
                    break;

                case 4:
                    System.out.println("Thoát chương trình.");
                    return;

                default:
                    System.out.println("Sai lựa chọn!");
            }
        }
    }
}

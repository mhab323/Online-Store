package utils;

import java.util.Scanner;

public class ManageUtils {

    public static Status validString(String str){
        if(str.isEmpty()){
            return Status.NO_INPUT;
        }
        return Status.SUCCESS;
    }
    public static Status validInteger(String num){
        if (num.isEmpty()){
            return Status.NO_INPUT;
        }
        try {
            Integer.parseInt(num);
        }catch (NumberFormatException e){
            return Status.INVALID_INTEGER;
        }
        return Status.SUCCESS;
    }
    public static Status validDouble(String num){
        if (num.isEmpty()){
            return Status.NO_INPUT;
        }
        try {
            Double.parseDouble(num);
        }catch (NumberFormatException e){
            return Status.INVALID_DOUBLE;
        }
        return Status.SUCCESS;
    }

    public static Status validateRange(int num, int maxVal) {
        if (num >= 0 && num <= maxVal){
            return Status.SUCCESS;
        }
        return Status.INVALID_RANGE;
    }

    public static String getValidStringInput(Scanner scanner) {
        Status status;
        ManageInput manageInput = new ManageInput();
        do {
            String str = scanner.nextLine();
            status = manageInput.setString(str);
            if (!status.equals(Status.SUCCESS)) {
                System.out.println(status.getDescription());
            }
        } while (!status.equals(Status.SUCCESS));
        return manageInput.getStr();
    }


    public static String sqlEscape(String s) {
        return s == null ? "" : s.replace("'", "''");
    }
}

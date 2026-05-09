package util;

import java.util.Random;

public class Genratorservice {
    public String OTPgenrator() throws Exception {
        System.out.println("Wait a few seconds for OTP...");
        Thread.sleep(1000);
        Random random = new Random();
        StringBuilder OTP = new StringBuilder();

        for (int i = 0; i < 4; i++) {
            int digit = random.nextInt(10); 
            OTP.append(digit);
        }

        return OTP.toString();
    }



  public String IDgenrator() throws Exception {
    System.out.println("Wait few second... For your ID");
    Thread.sleep(1000);
    Random random = new Random();
    StringBuilder ID = new StringBuilder();
    for (int i = 0; i < 6; i++) {
      int digit = random.nextInt(10);
      ID.append(digit);
    }
    return ID.toString();
  }
}

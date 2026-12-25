
package com.placement;

import java.util.Scanner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Admin Password: ");
        String password = sc.nextLine();

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String encryptedPassword = encoder.encode(password);

        System.out.println("Encrypted Password: " + encryptedPassword);

        sc.close();
    }
}

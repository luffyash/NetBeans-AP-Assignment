package stbdapp;

// importing the input output and network libraries
import java.io.*;
import java.net.*;
import java.util.Scanner;

// setup the thread code to run witout errors
class StdbClientThread implements Runnable {

    public void run() {
        try {
            // creating the input using the Scanner class 
            Scanner inp = new Scanner(System.in);

            // Text displayed before user enters the student id and assigning the student id to a variable and also another input next line to fix the bug which caused the next line to be taken as input without user interaction
            System.out.println("Enter Student ID:");
            int StudentID = inp.nextInt();
            inp.nextLine();

            // Message to enter service code and assginment of the variable for it
            System.out.println("Enter Service Code:");
            String ServiceCode = inp.nextLine();

            // Message to enter priority type and assignment of the variable for it
            System.out.println("Enter Priority Type:");
            String PriorityType = inp.nextLine();
            
            // An Extra line for better readability in the terminal
            System.out.println();

            // Connecting to Server to send and receive data at port 5252
            Socket SerVer = new Socket("localhost", 5252);

            // Creating a data output stream to send data 
            DataOutputStream DaTaOutPutStream = new DataOutputStream(SerVer.getOutputStream());

            // Sending the Student ID, Service Code and Priority Type to the server
            DaTaOutPutStream.writeInt(StudentID);
            DaTaOutPutStream.writeUTF(ServiceCode);
            DaTaOutPutStream.writeUTF(PriorityType);
            DaTaOutPutStream.flush();
            
            // Creating a datainput stream and receiving Student Details
            DataInputStream DaTaInPutStream = new DataInputStream(SerVer.getInputStream());
            String StudentName = DaTaInPutStream.readUTF();
            int StudentAge = DaTaInPutStream.readInt();
            String ScholarshipType = DaTaInPutStream.readUTF();
            
            // receiving service details from the server
            String ServiceDescription = DaTaInPutStream.readUTF();
            double ServiceBaseFee = DaTaInPutStream.readDouble();
            
            // receiving the scholarship-based discount, age-based adjustment, priority-based extra charge, final bill and expected delivery time
            double ScholarshipDiscount = DaTaInPutStream.readDouble();
            String AgeBasedAdjustment = DaTaInPutStream.readUTF();
            String PriorityBasedCharge = DaTaInPutStream.readUTF();
            double FinalBill = DaTaInPutStream.readDouble();
            String ExpectedDeliveryTime = DaTaInPutStream.readUTF();

            // displaying the student details from the server
            System.out.println("Student Details");
            System.out.println("Student Name: " + StudentName);
            System.out.println("Student Age: " + StudentAge);
            System.out.println("Scholarship Type: " + ScholarshipType);
            
            // Extra line for better readability
            System.out.println();
            
            // displaying the service details from the server
            System.out.println("Service Details");
            System.out.println("Service Description: " + ServiceDescription);
            System.out.println("Service Amount: " + ServiceBaseFee + " OMR");
            
            // An Extra Line For Better Readability
            System.out.println();
            
            // displaying the calculated values from the server
            System.out.println("Calculated Values");
            System.out.println("Scholarship Discount: " + ScholarshipDiscount + " OMR");
            System.out.println("Age-Based Adjustment: " + AgeBasedAdjustment);
            System.out.println("Priority-Based Extra Charge: " + PriorityBasedCharge);
            System.out.println("Final Bill Amount: " + FinalBill + " OMR");
            System.out.println("Delivery Time: " + ExpectedDeliveryTime);
            
            // Closing the different data streams and the server connection
            DaTaOutPutStream.close();
            DaTaInPutStream.close();
            SerVer.close();
            
        // Catching the exceptions and errors so that if the program crashes we know a lot more about the errors
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
// This is the main class matching the filename
public class StdbClient {
// This is hte main method where the Client Thread Class is created, and a new thread is created
    public static void main(String[] args) {
        StdbClientThread STdbCT = new StdbClientThread();
        Thread StdbCT = new Thread(STdbCT);
        StdbCT.start();

    }

}
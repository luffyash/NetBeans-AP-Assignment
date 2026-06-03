package stbdapp;

// importing the necessary libraries for input, output, networks and databases communication
import java.io.*;
import java.net.*;
import java.sql.*;
 
// Creating the Server Thread with all the code which will run when the server successfully completes a connection
class StdbServerThread implements Runnable
{
 public void run()
 {
     try
     {  // launching the server at port 5252
         ServerSocket SerVerSocket = new ServerSocket(5252);
         Socket SerVer = SerVerSocket.accept();
         System.out.println("Server Started listening for connections at port 5252");
         
         // Creating the data input and output stream which will be used throughout the whole of the server code
         DataInputStream DaTaInPutStream = new DataInputStream(SerVer.getInputStream());
         DataOutputStream DaTaOutPutStream = new DataOutputStream(SerVer.getOutputStream());

         // Getting the StudentID, Service Code and Priority Type from the client
         int StudentID = DaTaInPutStream.readInt();
         String ServiceCode = DaTaInPutStream.readUTF();
         String PriorityType = DaTaInPutStream.readUTF();
         
         // Connecting to the database to get the data
         String Host = "jdbc:derby://localhost:1527/StudentDB";
         String UserName= "stddb";
         String PassWord= "123";
         Connection con = DriverManager.getConnection(Host, UserName, PassWord);
         
         // Creating a statement to execute the SQL query and assigning the result to varible to be able to iterate through it
         Statement stmtstd = con.createStatement();
         String queryStd = "SELECT * FROM STDDB.STUDENTS WHERE STDID=" + StudentID;
         stmtstd.execute(queryStd);
         ResultSet ReSultSetStd = stmtstd.getResultSet();
         
         // Intializing the variables without there values so when changed in local scope it changes the global scope as well
         String StudentName = "";
         int StudentAge = 0;
         String ScholarshipType = "";
        
         // iterating over the values in the sql query
         while(ReSultSetStd.next())
         {
             // getting the Row values into variables to be able to manipulate them in the future
             StudentName = ReSultSetStd.getString("STDNAME");
             StudentAge = ReSultSetStd.getInt("STDAGE");
             ScholarshipType = ReSultSetStd.getString("STDSCHOLARTYPE");

             // Sending the Student Details to the Client
             DaTaOutPutStream.writeUTF(StudentName);
             DaTaOutPutStream.writeInt(StudentAge);
             DaTaOutPutStream.writeUTF(ScholarshipType);
             
             // Step that sends the data to the client
             DaTaOutPutStream.flush();
         }
        
        // Querying the data from the Services tabled using the service code then iterating over it and having the final logic to do the calculations
        Statement stmtser = con.createStatement();
        String querySer = "SELECT * FROM STDDB.SERVICES WHERE SERCODE='" + ServiceCode + "'";
        stmtser.execute(querySer);
        ResultSet ReSultSetSer = stmtser.getResultSet();
        
        // Same as before Declaring the variables in global scope so in local scope global scope is changed
        String ServiceDescription;
        double ServiceBaseFee;
        
        // Iterating over the values in the sql query
        while(ReSultSetSer.next()) {
            // Getting the Service Description and Base Fee
            ServiceDescription = ReSultSetSer.getString("SERDESCRIPTION");
            ServiceBaseFee = ReSultSetSer.getInt("SERBASEFEE");
            
            // Create a new DataOutputStream Sending the Service Description and Base Fee to the Client
            
            DaTaOutPutStream.writeUTF(ServiceDescription);
            DaTaOutPutStream.writeDouble(ServiceBaseFee);
            
            // Declaring variables the conditionals will change
            double ScholarshipDiscount = 0.0;
            double AgeBasedAdjustment = 0.0;
            double PriorityBasedCharge = 0.0;
            String ExpectedDeliveryTime = "";
            String AgeBasedAdjustmentRepresent = "";
            String PriorityBasedRepresent = "";
            
            // Calculating the Scholarhip Based Discount
            if("Dean's List".equals(ScholarshipType))
                ScholarshipDiscount = 0.15 * ServiceBaseFee;
            else if("Economically Weak".equals(ScholarshipType))
                ScholarshipDiscount = 0.2 * ServiceBaseFee;
            else
                ScholarshipDiscount = 0.1 * ServiceBaseFee;
            
            // Calculating the Age Based Adjustment
            // For discount if less than or equal to 18 there is charge of 5% but to show the representation to be user friendly using a match.absolute value function
            if(StudentAge <= 18) {
                AgeBasedAdjustment = -0.05 * ServiceBaseFee;
                AgeBasedAdjustmentRepresent = Math.abs(AgeBasedAdjustment) + " OMR" + " Discount";
            }
            else if(StudentAge >= 19 && StudentAge <= 23) {
                AgeBasedAdjustment = 0 * ServiceBaseFee;
                AgeBasedAdjustmentRepresent = "No Change";
            }
            else if(StudentAge > 23) {
                AgeBasedAdjustment = 0.05 * ServiceBaseFee;
                AgeBasedAdjustmentRepresent = AgeBasedAdjustment + " OMR" + " Charge";
            }
            
            // Calculating the Priority Based Charge and Assigning the Expected Delivery time
            // Using .equals since function here to check if the string content is equal as the other method just checks objects
            if("Normal".equals(PriorityType)) {
                PriorityBasedCharge = 0;
                PriorityBasedRepresent = "" + PriorityBasedCharge + " Charge";
                ExpectedDeliveryTime = "30–45 minutes";
            }
            else if("Express".equals(PriorityType)) {
                PriorityBasedCharge = 0.1 * ServiceBaseFee;
                PriorityBasedRepresent = "" + PriorityBasedCharge + " OMR" + " Charge";
                ExpectedDeliveryTime = "15–20 minutes";
            }
            
            // Calculating the Final Bill
            double FinalBill = (ServiceBaseFee - ScholarshipDiscount) + AgeBasedAdjustment + PriorityBasedCharge;
            
            // Sending all the calculated values and for values which can be negative or positive based on if its a discount or extra charge the absolute value is taken by math.abs built in method
            DaTaOutPutStream.writeDouble(ScholarshipDiscount);
            DaTaOutPutStream.writeUTF(AgeBasedAdjustmentRepresent);
            DaTaOutPutStream.writeUTF(PriorityBasedRepresent);
            DaTaOutPutStream.writeDouble(FinalBill);
            DaTaOutPutStream.writeUTF(ExpectedDeliveryTime);
            DaTaOutPutStream.flush();
        }
        
        // Closing the data input and output streams and client connection
        DaTaOutPutStream.close();
        DaTaInPutStream.close();
        SerVer.close();
     }
     // Catching errors to provide me with useful information to troubleshoot and debug the system
     catch(Exception e)
     {
        e.printStackTrace();
     }
 }
}
// Here the main class is declared
public class StdbServer {
// Creation of the main method and Server Thread class created and new Thread created and started
 public static void main(String[] args) {
        StdbServerThread STdbST = new StdbServerThread();
        Thread StdbST = new Thread(STdbST);
        StdbST.start();
    }
}
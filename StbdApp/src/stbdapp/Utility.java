package stbdapp;

// importing the relevant libraries for taking input and dynamic arrays because that is needed for this current program
import java.util.Scanner;
import java.util.ArrayList;

public class Utility {
    public static void main(String[] args) {
        // creating the scanner object
        Scanner inp = new Scanner(System.in);
        
        // Giving Introduction to the user and directions to use the program
        System.out.println("Welcome to the Printing Service");
        System.out.println("Add, Remove or Display Your Current Printing Queue");
        System.out.println("To Add, first type Add then enter then type what you want to add, this adds a item at the end of the queue");
        System.out.println("To R    emove do the same as above this removes the last item in queue");
        System.out.println("To Display Just type Display");
        System.out.println("To Exit the Program Just Type Exit");
        
        // Creation of the dynamic array
        ArrayList<String> queue = new ArrayList<>();
        
        // Infinite while loop to keep taking input from the user until the user exits with this break happens in the future
        while(true) {
            
            // input for the command
            String command = inp.nextLine();
            
            // at each conditional start the command string content checked with 
            if("Add".equals(command)) {
                
                // String value entered by the user saved which is the filename to be added to the queue
                String item = inp.nextLine();
                
                // the string value added to the array
                queue.add(item);
            } else if ("Remove".equals(command)) {
                // last filename in the queue removed
                queue.remove(queue.size() - 1);
            } else if ("Display".equals(command)) {
                // iteration over the entire queue and display
                for (int i = 0; i < queue.size(); i++){
                    // then printing of all those items to the command line
                    System.out.println(queue.get(i));
                }
                // If exit type infinite loop broken and the program ends
            } else if ("Exit".equals(command)) {
                break;
            }
        }
    }
}

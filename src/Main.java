import legecy.panda.Client;
import java.util.Scanner;

/**
 * Begin the client
 */
public class Main
{
  /**
   * Shut javaDoc up
   */
  public Main(){}

  /**
   * Initialize the client
   * @param args Arguments from the command
   */
  public static void main(String[] args)
  {
    Client client = new Client(4321);
    
    // Option 1: Simple start (use Ctrl+C to stop)
    // client.start();
    
    // Option 2: Interactive mode
    Thread serverThread = new Thread(() -> client.start());
    serverThread.start();
    
    Scanner scanner = new Scanner(System.in);
    System.out.println("Type 'quit' or 'exit' to stop the server:");
    
    while(scanner.hasNextLine())
    {
      String input = scanner.nextLine().trim().toLowerCase();
      if(input.equals("quit") || input.equals("exit"))
      {
        client.stop();
        break;
      }
    }
    
    scanner.close();
    System.out.println("Main method exiting...");
  }
}
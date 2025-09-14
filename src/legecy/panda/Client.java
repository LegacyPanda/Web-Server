package legecy.panda;

import java.io.IOException;
import java.net.ServerSocket;

/**
 * Client for the user that is multithreaded
 */
public class Client
{
  private ServerSocket socket;
  private volatile boolean running = false;
  
  public Client(int port)
  {
    try
    {
      this.socket = new ServerSocket(port);
      running = true;
      
      // Add shutdown hook for graceful shutdown
      Runtime.getRuntime().addShutdownHook(new Thread(() -> {
        System.out.println("\nShutdown signal received. Closing server...");
        shutdown();
      }));
      
    }catch(IOException ex)
    {
      ex.printStackTrace();
      running = false;
    }
  }

  public void start()
  {
    System.out.println("Server started on port " + socket.getLocalPort());
    System.out.println("Press Ctrl+C to stop the server");
    
    while(running)
    {
      try
      {
        Thread thread = new Thread(new Handler(this.socket.accept()));
        thread.start();
      }catch(IOException ex)
      {
        if(running) // Only print error if we're still supposed to be running
        {
          ex.printStackTrace();
        }
      }
    }
    
    System.out.println("Server stopped.");
  }
  
  public void shutdown()
  {
    running = false;
    try
    {
      if(socket != null && !socket.isClosed()) 
      {
        socket.close();
      }
    }catch(IOException ex)
    {
      ex.printStackTrace();
    }
  }
  
  // Method to stop server programmatically
  public void stop()
  {
    shutdown();
  }
}
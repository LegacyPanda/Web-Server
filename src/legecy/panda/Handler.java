package legecy.panda;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.StringTokenizer;
import java.io.File;
import java.io.FileInputStream;

public class Handler implements Runnable
{
  private Socket socket;
  final static private String location = "../data/";

  public Handler(Socket socket)
  {
    this.socket = socket;
  }

  @Override
  public void run()
  {
    BufferedReader in = null;
    DataOutputStream dos = null;

    try
    {
      in = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
      dos = new DataOutputStream(new BufferedOutputStream(this.socket.getOutputStream()));

      String line = "";
      
      while((line = in.readLine()) != null)
      {
        if(line.startsWith("GET"))
        {
          StringTokenizer tokens = new StringTokenizer(line);
          String request = tokens.nextToken();
          String filename = tokens.nextToken();

          if(filename.indexOf('/') == 0)
          {
            filename = filename.substring(1);
            System.out.println(request);
          }

          File handle = null;

          if(filename.endsWith(".jpg"))
          {
            handle = new File(location + filename + "jpg");
          }
          else if(filename.equals("Sample"))
          {
            handle = new File(location + filename + ".m4v");
          }
          else if(filename.equals("Afrikaans") || filename.equals("Zulu") || filename.equals("ZuluWithImage"))
          {
            handle = new File(location + filename + ".html");
          }else if(filename.equals("TestVid"))
          {
            handle = new File(location + filename + ".html");
          }

          if(handle == null || !handle.exists())
          {
            sendErrorHeader(dos, 404, "File does not exist");
          }else
          {
            dos.writeBytes("HTTP/1.1 200 OK\r\n");
            dos.writeBytes("Connection: close\r\n");

            if(filename.equals("Afrikaans")||filename.equals("Zulu")||filename.equals("ZuluWithImage")||filename.equals("TestVid"))
            {
              dos.writeBytes("Content-Type: text/html\r\n");
            }else if(filename.endsWith("jpg"))
            {
              dos.writeBytes("Content-Type: image/jpeg\r\n");
            }else if(filename.endsWith("m4v"))
            {
              dos.writeBytes("Content-Type: video/mp4\r\n");
            }

            dos.writeBytes("Content-Length: " + handle.length() + "\r\n");
            dos.writeBytes("\r\n");

            try
            {
              FileInputStream fis = new FileInputStream(handle);
              BufferedInputStream bis = new BufferedInputStream(fis);

              byte[] buffer = new byte[1024];
              int n = 0;
              
              while((n = bis.read(buffer)) > 0)
              {
                dos.write(buffer, 0, n);
              }

              bis.close();
              fis.close();
            }catch(IOException ex)
            {
              ex.printStackTrace();
            }
            dos.flush();
          }
        }else
        {
          sendErrorHeader(dos, 501, "Command not supported/ Invalid request");
        }
      }
    }catch(IOException ex)
    {
      ex.printStackTrace();
    }
    finally
    {
      // Close resources
      try
      {
        if(in != null) in.close();
        if(dos != null) dos.close();
        if(socket != null) socket.close();
      }catch(IOException ex)
      {
        ex.printStackTrace();
      }
    }
  }

  private void sendErrorHeader(DataOutputStream dos, int code, String error)
  {
    String content = "<html><head><title>AN ERROR OCCURRED</title></head>";
    content += "<body>Message: " + error + "</body></html>";

    String errorString = "";

    switch(code)
    {
      case 404:
        errorString = "404 Not Found";
        break;

      case 500:
        errorString = "500 Internal Server Error";
        break;
        
      case 501:
        errorString = "501 Not Implemented";
        break;
    }

    try
    {
      dos.writeBytes("HTTP/1.1 " + code + " " + errorString + "\r\n");
      dos.writeBytes("Connection: close\r\n");
      dos.writeBytes("Content-Type: text/html\r\n");
      dos.writeBytes("Content-Length: " + content.getBytes().length + "\r\n");
      dos.writeBytes("\r\n");
      dos.writeBytes(content);
      dos.flush();
    }catch(IOException ex)
    {
      ex.printStackTrace();
    }
  }
}
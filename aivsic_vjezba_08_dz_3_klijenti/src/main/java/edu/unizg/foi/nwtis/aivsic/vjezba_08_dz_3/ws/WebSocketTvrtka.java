package edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.ws;

import java.io.IOException;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import edu.unizg.foi.nwtis.aivsic.vjezba_08_dz_3.GlobalniPodaci;
import jakarta.inject.Inject;
import jakarta.websocket.CloseReason;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

@ServerEndpoint("/ws/tvrtka")
public class WebSocketTvrtka {


  @Inject
  private GlobalniPodaci globalniPodaci;

  static Queue<Session> queue = new ConcurrentLinkedQueue<>();

  private static String kreirajPoruku(String status, int brojObracuna, String internaPoruka) {
    return status + ";" + brojObracuna + ";" + (internaPoruka != null ? internaPoruka : "");
  }

  public static void send(String poruka) {
    try {
      for (Session session : queue) {
        if (session.isOpen()) {
          System.out.println("Šaljem poruku: " + poruka);
          session.getBasicRemote().sendText(poruka);
        }
      }
    } catch (IOException ex) {
      System.out.println(ex.getMessage());
    }
  }

  @OnOpen
  public void openConnection(Session session, EndpointConfig conf) {
    queue.add(session);
    System.out.println("Otvorena veza.");
  }

  @OnClose
  public void closedConnection(Session session, CloseReason reason) {
    queue.remove(session);
    System.out.println("Zatvorena veza.");
  }

  @OnMessage
  public void Message(Session session, String poruka) {
    System.out.println("Primljena poruka: " + poruka);

    if (poruka.startsWith("INTERNAPORUKA;")) {
      String internaPoruka = poruka.substring("INTERNAPORUKA;".length());
      String status = "RADI";
      int brojObracuna = globalniPodaci.getBrojObracuna();

      String porukaSlanje = kreirajPoruku(status, brojObracuna, internaPoruka);
      WebSocketTvrtka.send(porukaSlanje);
    } else {
      WebSocketTvrtka.send(poruka);
    }
  }

  @OnError
  public void error(Session session, Throwable t) {
    queue.remove(session);
    System.out.println("Zatvorena veza zbog pogreške.");
  }
}

package servidor;

// punto de entrada del servidor de chat
import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            // crea el servidor en el puerto 49171
            SocketTCPServer servidor = new SocketTCPServer(49171);
            
            // inicia el servidor y se queda esperando la conexion de un cliente
            servidor.start();
            
            // abre los canales para comunicarse con texto
            servidor.abrirCanalesDeTexto();
            
            System.out.println("\n--- chat iniciado. ---\n");

            // creamos un hilo para estar siempre escuchando lo que dice el cliente
            // asi podemos escribir nosotros a la vez que leemos
            Thread hiloEscucha = new Thread(() -> {
                try {
                    while (true) {
                        // lee el mensaje del cliente
                        String mensajeRecibido = servidor.leerMensajeTexto();
                        
                        // si el cliente se desconecta el mensaje es null
                        if (mensajeRecibido == null) {
                            System.out.println("\n[aviso] el cliente se ha desconectado.");
                            break;
                        }
                        // muestra el mensaje por pantalla y un salto para que quede limpio
                        System.out.println("\n[cliente]: " + mensajeRecibido);
                        System.out.print("> ");
                    }
                } catch (IOException e) {
                    System.out.println("\n[aviso] conexion cerrada.");
                }
            });
            
            // iniciamos el hilo que escucha en segundo plano
            hiloEscucha.start();
            
            // bucle para estar siempre pidiendo texto para enviar al cliente
            try ( // usamos un scanner para leer lo que escribimos en el servidor
                    Scanner sc = new Scanner(System.in)) {
                // bucle para estar siempre pidiendo texto para enviar al cliente
                while (true) {
                    System.out.print("> ");
                    String miMensaje = sc.nextLine();
                    
                    // si escribimos salir se rompe el bucle y acaba el programa
                    if (miMensaje.equalsIgnoreCase("salir")) {
                        break;
                    }
                    
                    // envia el mensaje al cliente
                    servidor.enviarMensajeTexto(miMensaje);
                }
                // cerramos todo al terminar para no dejar puertos abiertos
            }
            servidor.cerrarCanalesDeTexto();
            servidor.stop();
            
            // paramos el programa por completo para matar el hilo de escucha
            System.exit(0);

        } catch (IOException ioe) {
            // si hay algun fallo en la comunicacion o conexion
            System.out.println("error: " + ioe.getMessage());
        }
    }
}

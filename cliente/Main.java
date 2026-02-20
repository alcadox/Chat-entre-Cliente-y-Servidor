package cliente;

// este archivo es el punto de entrada del cliente para el chat
import java.io.IOException;
import java.net.UnknownHostException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        // scanner para leer texto desde consola
        try (Scanner sc = new Scanner(System.in)) {
            
            // bucle infinito para poder conectar de nuevo si nos salimos
            while (true) {
                System.out.print("ip del servidor (vacio para salir): ");
                String ipServidor = sc.nextLine();
                
                // si deja la linea en blanco se sale del programa
                if (ipServidor.isBlank()) break;
                
                // crea una instancia del cliente con la ip y puerto especificados
                SocketTCPClient cliente = new SocketTCPClient(ipServidor, 49171);
                
                try {
                    // se conecta al servidor
                    cliente.start();
                    // prepara los canales para enviar y recibir texto
                    cliente.abrirCanalesDeTexto();
                    
                    System.out.println("\n--- chat iniciado. ---\n");

                    // creamos un hilo para estar siempre escuchando al servidor
                    // asi podemos recibir mensajes por consola mientras escribimos los nuestros
                    Thread hiloEscucha = new Thread(() -> {
                        try {
                            while (true) {
                                // lee el mensaje que envia el servidor
                                String mensajeRecibido = cliente.leerMensajeTexto();
                                
                                // si el servidor cierra la conexion llega un null
                                if (mensajeRecibido == null) {
                                    System.out.println("\n[aviso] el servidor se ha desconectado.");
                                    break;
                                }
                                // muestra el mensaje del servidor por pantalla
                                System.out.println("\n[servidor]: " + mensajeRecibido);
                                System.out.print("> ");
                            }
                        } catch (IOException e) {
                            System.out.println("\n[aviso] conexion cerrada.");
                        }
                    });
                    
                    // iniciamos el hilo que escucha de fondo
                    hiloEscucha.start();
                    
                    // bucle principal para que nosotros escribamos mensajes
                    while (true) {
                        System.out.print("> ");
                        String miMensaje = sc.nextLine();
                        
                        // si escribimos salir nos desconectamos
                        if (miMensaje.equalsIgnoreCase("salir")) {
                            break;
                        }
                        
                        // envia el mensaje escrito al servidor
                        cliente.enviarMensajeTexto(miMensaje);
                    }
                    
                    // cierra los canales de texto de forma segura
                    cliente.cerrarCanalesDeTexto();
                    // desconecta del servidor por completo
                    cliente.stop();
                    
                    // forzamos salir para matar el hilo de escucha y que no se quede colgado
                    System.exit(0);
                    
                } catch (UnknownHostException e) {
                    // si no encuentra el host (servidor)
                    System.out.println("error: " + e.getMessage());
                } catch (IOException e) {
                    // si hay algun problema con la conexion o envio de datos
                    System.out.println("error: " + e.getMessage());
                }
            }
        }
    }
}

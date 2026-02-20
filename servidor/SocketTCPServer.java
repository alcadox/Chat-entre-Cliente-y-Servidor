package servidor;

// esta clase maneja toda la logica para que el servidor acepte conexiones de clientes
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class SocketTCPServer {

    // atributos privados para la conexion
    private final ServerSocket serverSocket; // el socket servidor que escucha conexiones
    private Socket socket; // el socket que representa la conexion con un cliente
    private InputStream is; // flujo para recibir datos en bytes
    private OutputStream os; // flujo para enviar datos en bytes
    
    // canales de texto
    private InputStreamReader isr; // convierte bytes en caracteres
    private BufferedReader br; // lee lineas de texto
    private PrintWriter pw; // envia texto formateado

    // constructor que prepara el socket servidor para escuchar en un puerto especifico
    public SocketTCPServer (int puerto) throws IOException {
        serverSocket = new ServerSocket(puerto);
    }
    
    // este metodo espera a que un cliente se conecte y abre los canales de comunicacion
    public void start() throws IOException {
        System.out.println("(servidor) esperando conexiones...");
        // accept se queda esperando hasta que algun cliente se conecte
        socket = serverSocket.accept();
        // una vez conectado, obtiene el flujo para recibir datos
        is = socket.getInputStream();
        // y el flujo para enviar datos
        os = socket.getOutputStream();
        System.out.println("(servidor) conexion establecida.");
    }

    // cierra todos los flujos y el socket servidor
    public void stop() throws IOException {
        System.out.println("(servidor) cerrando conexiones...");
        if (is != null) is.close();
        if (os != null) os.close();
        if (socket != null) socket.close();
        if (serverSocket != null) serverSocket.close();
        System.out.println("(servidor) conexiones cerradas.");
    }

    // prepara los canales para trabajar con texto en lugar de bytes
    public void abrirCanalesDeTexto() {
        // convierte el flujo de bytes en caracteres
        isr = new InputStreamReader(is);
        // crea un buffer para leer lineas
        br = new BufferedReader(isr);
        // crea un escritor de texto (true es autoflush para enviar al instante)
        pw = new PrintWriter(os, true);
    }

    // cierra los canales de texto de forma correcta
    public void cerrarCanalesDeTexto() throws IOException {
        if (br != null) br.close();
        if (isr != null) isr.close();
        if (pw != null) pw.close();
    }

    // lee el mensaje que envia el cliente
    public String leerMensajeTexto() throws IOException {
        // readline espera a que llegue una linea completa en silencio
        return br.readLine();
    }

    // envia un mensaje al cliente
    public void enviarMensajeTexto(String mensaje) {
        // println envia el texto y un salto de linea para que el cliente lo reciba
        pw.println(mensaje);
    }
}

package cliente;

// esta clase maneja toda la logica de conexion del cliente con el servidor
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;

public class SocketTCPClient {

    // atributos privados para guardar datos de la conexion
    private final String serverIP; // la ip del servidor
    private final int serverPort; // el puerto del servidor
    private Socket socket; // el socket que conecta con el servidor
    private InputStream is; // para recibir datos en bytes
    private OutputStream os; // para enviar datos en bytes
    
    // canales de texto
    private InputStreamReader isr; // convierte bytes en caracteres
    private BufferedReader br; // lee lineas de texto de forma eficiente
    private PrintWriter pw; // envia texto formateado al servidor

    // constructor que guarda la ip y puerto del servidor
    public SocketTCPClient(String serverIP, int serverPort) {
        this.serverIP = serverIP;
        this.serverPort = serverPort;
    }

    // este metodo crea la conexion con el servidor y abre los canales
    public void start() throws UnknownHostException, IOException {
        System.out.println("(cliente) estableciendo conexion...");
        // crea el socket con la ip y puerto especificados
        socket = new Socket(serverIP, serverPort);
        // obtiene el flujo para enviar datos
        os = socket.getOutputStream();
        // obtiene el flujo para recibir datos
        is = socket.getInputStream();
        System.out.println("(cliente) conexion establecida.");
    }

    // cierra todos los flujos y desconecta el socket
    public void stop() throws IOException {
        System.out.println("(cliente) cerrando conexiones...");
        if (is != null) is.close();
        if (os != null) os.close();
        if (socket != null) socket.close();
        System.out.println("(cliente) conexiones cerradas.");
    }

    // prepara los canales para trabajar con texto en lugar de bytes puros
    public void abrirCanalesDeTexto() {
        // convierte el flujo de bytes de entrada en caracteres
        isr = new InputStreamReader(is);
        // crea un buffer para leer lineas de texto eficientemente
        br = new BufferedReader(isr);
        // crea un escritor que manda texto formateado (autoflush en true)
        pw = new PrintWriter(os, true);
    }

    // cierra todos los canales de texto de forma correcta
    public void cerrarCanalesDeTexto() throws IOException {
        if (br != null) br.close();
        if (isr != null) isr.close();
        if (pw != null) pw.close();
    }

    // lee una linea de texto del servidor y la devuelve
    public String leerMensajeTexto() throws IOException {
        // el readline se queda esperando hasta que llega la linea completa de fondo
        return br.readLine();
    }

    // envia un mensaje de texto al servidor
    public void enviarMensajeTexto(String mensaje) {
        // println envia el texto y un salto de linea oculto
        pw.println(mensaje);
    }
}
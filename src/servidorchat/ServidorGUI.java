package servidorchat;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.ArrayList;

public class ServidorGUI extends JFrame {

    private JTextArea areaServidor;
    private JButton btnIniciar;

    private ServerSocket serverSocket;

    private ArrayList<ClienteHandler> clientes = new ArrayList<>();

    public ServidorGUI() {

        setTitle("Servidor del chat");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        areaServidor = new JTextArea();
        areaServidor.setEditable(false);

        JScrollPane scroll = new JScrollPane(areaServidor);

        btnIniciar = new JButton("Iniciar servidor");

        btnIniciar.addActionListener(e -> iniciarServidor());

        add(scroll, BorderLayout.CENTER);
        add(btnIniciar, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void iniciarServidor() {

        btnIniciar.setEnabled(false);

        new Thread(() -> {

            try {

                serverSocket = new ServerSocket(1234);

                areaServidor.append("Servidor iniciado en puerto 1234\n");

                while (true) {

                    Socket socket = serverSocket.accept();

                    ClienteHandler cliente = new ClienteHandler(socket);

                    clientes.add(cliente);

                    cliente.start();

                    areaServidor.append("Se conecto un usuario\n");
                }

            } catch (Exception e) {

                areaServidor.append("Error: " + e.getMessage() + "\n");
            }

        }).start();
    }

    private void broadcast(String mensaje) {

        for (ClienteHandler cliente : clientes) {

            cliente.enviarMensaje(mensaje);
        }
    }

    class ClienteHandler extends Thread {

        private Socket socket;
        private BufferedReader entrada;
        private PrintWriter salida;

        private String nombre;

        public ClienteHandler(Socket socket) {

            this.socket = socket;
        }

        @Override
        public void run() {

            try {

                entrada = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                salida = new PrintWriter(
                        socket.getOutputStream(), true);

                nombre = entrada.readLine();

                broadcast("🔵 " + nombre + " se conecto al chat");

                areaServidor.append(nombre + " conectado\n");

                String mensaje;

                while ((mensaje = entrada.readLine()) != null) {

                    String mensajeCompleto =
                            nombre + ": " + mensaje;

                    areaServidor.append(mensajeCompleto + "\n");

                    broadcast(mensajeCompleto);
                }

            } catch (Exception e) {

                areaServidor.append(nombre + " se fue\n");

            } finally {

                clientes.remove(this);

                broadcast("🔴 " + nombre + " se fue del chat");

                try {
                    socket.close();
                } catch (Exception e) {
                }
            }
        }

        public void enviarMensaje(String mensaje) {

            salida.println(mensaje);
        }
    }

    public static void main(String[] args) {

        new ServidorGUI();
    }
}
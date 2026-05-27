package servidorchat;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class ClienteGUI extends JFrame {

    private JTextArea areaChat;

    private JTextField txtMensaje;
    private JTextField txtIP;
    private JTextField txtPuerto;
    private JTextField txtNombre;

    private JButton btnConectar;
    private JButton btnEnviar;

    private Socket socket;

    private BufferedReader entrada;
    private PrintWriter salida;

    public ClienteGUI() {

        setTitle("Chat usuario");
        setSize(600, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel superior = new JPanel(new GridLayout(2, 4));

        txtNombre = new JTextField();
        txtIP = new JTextField("localhost");
        txtPuerto = new JTextField("5000");

        btnConectar = new JButton("Conectar");

        superior.add(new JLabel("Nombre"));
        superior.add(txtNombre);

        superior.add(new JLabel("IP"));
        superior.add(txtIP);

        superior.add(new JLabel("Puerto"));
        superior.add(txtPuerto);

        superior.add(new JLabel(""));
        superior.add(btnConectar);

        areaChat = new JTextArea();
        areaChat.setEditable(false);

        JScrollPane scroll = new JScrollPane(areaChat);

        JPanel inferior = new JPanel(new BorderLayout());

        txtMensaje = new JTextField();

        btnEnviar = new JButton("Enviar");

        inferior.add(txtMensaje, BorderLayout.CENTER);
        inferior.add(btnEnviar, BorderLayout.EAST);

        add(superior, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);

        btnConectar.addActionListener(e -> conectar());

        btnEnviar.addActionListener(e -> enviarMensaje());

        setVisible(true);
    }

    private void conectar() {

        try {

            String ip = txtIP.getText();

            int puerto =
                    Integer.parseInt(txtPuerto.getText());

            String nombre =
                    txtNombre.getText();

            socket = new Socket(ip, puerto);

            entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            salida = new PrintWriter(
                    socket.getOutputStream(), true);

            salida.println(nombre);

            areaChat.append("Conectado al chat\n");

            new Thread(() -> {

                try {

                    String mensaje;

                    while ((mensaje = entrada.readLine()) != null) {

                        areaChat.append(mensaje + "\n");
                    }

                } catch (Exception e) {

                    areaChat.append("Conexión cerrada\n");
                }

            }).start();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "No se pudo conectar");
        }
    }

    private void enviarMensaje() {

        try {

            String mensaje = txtMensaje.getText();

            salida.println(mensaje);

            txtMensaje.setText("");

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this,
                    "No se pudo enviar");
        }
    }

    public static void main(String[] args) {

        new ClienteGUI();
    }
}
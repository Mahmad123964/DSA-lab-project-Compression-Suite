import java.util.HashMap;
import java.util.LinkedList;
import java.util.Stack;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.swing.*;



public class CompressionSimple {

    // =============================================
    //   STEP 1: Frequency Count - HashMap se
    // =============================================

    static HashMap<Character, Integer> countFrequency(String text) {
        HashMap<Character, Integer> freqMap = new HashMap<>();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (freqMap.containsKey(c)) {
                freqMap.put(c, freqMap.get(c) + 1); // pehle se hai, +1 karo
            } else {
                freqMap.put(c, 1); // pehli baar aaya, 1 rakho
            }
        }

        return freqMap;
    }


    //   STEP 2: Node Class


    static class Node {
        char ch;
        int  freq;
        Node left;
        Node right;

        Node(char ch, int freq) {
            this.ch    = ch;
            this.freq  = freq;
            this.left  = null;
            this.right = null;
        }
    }


    //   STEP 3: Huffman Tree - LinkedList se


    static Node buildHuffmanTree(HashMap<Character, Integer> freqMap) {


        LinkedList<Node> list = new LinkedList<>();
        for (char c : freqMap.keySet()) {
            list.add(new Node(c, freqMap.get(c)));
        }


        for (int i = 0; i < list.size(); i++) {
            for (int j = 0; j < list.size() - 1; j++) {
                if (list.get(j).freq > list.get(j + 1).freq) {
                    Node temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }


        while (list.size() > 1) {
            Node left   = list.removeFirst();
            Node right  = list.removeFirst();
            Node parent = new Node('\0', left.freq + right.freq);
            parent.left  = left;
            parent.right = right;


            boolean inserted = false;
            for (int i = 0; i < list.size(); i++) {
                if (parent.freq <= list.get(i).freq) {
                    list.add(i, parent);
                    inserted = true;
                    break;
                }
            }
            if (!inserted) list.addLast(parent);
        }

        return list.getFirst();
    }


    //   STEP 4: Codes Generate - Stack se


    static HashMap<Character, String> generateCodes(Node root) {
        HashMap<Character, String> codeMap = new HashMap<>();

        Stack<Node>   nodeStack = new Stack<>();
        Stack<String> codeStack = new Stack<>();

        nodeStack.push(root);
        codeStack.push("");

        while (!nodeStack.isEmpty()) {
            Node   current = nodeStack.pop();
            String code    = codeStack.pop();

            // Leaf node = character mil gaya
            if (current.left == null && current.right == null) {
                codeMap.put(current.ch, code.isEmpty() ? "0" : code);
            }

            if (current.right != null) {
                nodeStack.push(current.right);
                codeStack.push(code + "1");
            }
            if (current.left != null) {
                nodeStack.push(current.left);
                codeStack.push(code + "0");
            }
        }

        return codeMap;
    }


    //   STEP 5: Encode


    static String encode(String text, HashMap<Character, String> codeMap) {
        String encoded = "";
        for (int i = 0; i < text.length(); i++) {
            encoded = encoded + codeMap.get(text.charAt(i));
        }
        return encoded;
    }


    //   STEP 6: Decode


    static String decode(String bits, HashMap<Character, String> codeMap) {

        // Reverse map: code → character
        HashMap<String, Character> reverseMap = new HashMap<>();
        for (char c : codeMap.keySet()) {
            reverseMap.put(codeMap.get(c), c);
        }

        String result  = "";
        String current = "";

        for (int i = 0; i < bits.length(); i++) {
            current = current + bits.charAt(i);
            if (reverseMap.containsKey(current)) {
                result  = result + reverseMap.get(current);
                current = "";
            }
        }

        return result;
    }


    //   COMPRESS - sab steps ek saath


    static String lastEncoded = "";
    static HashMap<Character, String> lastCodeMap = new HashMap<>();

    static String compress(String text) {
        HashMap<Character, Integer> freqMap = countFrequency(text);
        Node root = buildHuffmanTree(freqMap);
        lastCodeMap = generateCodes(root);
        lastEncoded = encode(text, lastCodeMap);

        int    origBits = text.length() * 8;
        double saved    = (1.0 - (double) lastEncoded.length() / origBits) * 100;

        String result = "";
        result += "Original Text   : " + text + "\n";
        result += "Original Size   : " + origBits + " bits\n\n";
        result += "Frequencies     : " + freqMap + "\n";
        result += "Huffman Codes   : " + lastCodeMap + "\n\n";
        result += "Encoded Bits    : " + lastEncoded + "\n";
        result += "Encoded Size    : " + lastEncoded.length() + " bits\n";
        result += "Space Saved     : " + String.format("%.1f", saved) + "%\n\n";
        result += "Click 'Decompress' to verify.";
        return result;
    }

    static String decompressLast() {
        if (lastEncoded.isEmpty()) {
            return "Pehle Compress karo!";
        }
        String decoded = decode(lastEncoded, lastCodeMap);
        return "Decoded Text    : " + decoded;
    }


    //   FILE READ - koi bhi text file


    static String readFile(File file) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String         line;
        String         content = "";

        while ((line = reader.readLine()) != null) {
            content = content + line + "\n";
        }

        reader.close();
        return content.trim();
    }


    //   SAVE FILE


    static void saveFile(File file, String content) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(file));
        writer.write(content);
        writer.close();
    }


    //   GUI - MAIN WINDOW


    public static void main(String[] args) {

        // Main Window
        JFrame frame = new JFrame("Advanced File Compression Suite  —  M Ahmad");
        frame.setSize(750, 620);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(8, 8));
        frame.getContentPane().setBackground(new Color(28, 28, 42));

        // ── Title ──
        JLabel title = new JLabel("Advanced File Compression Suite", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        title.setOpaque(true);
        title.setBackground(new Color(31, 78, 121));
        title.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
        frame.add(title, BorderLayout.NORTH);

        // ── Center Panel ──
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(new Color(28, 28, 42));
        center.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // ── File Row ──
        JPanel fileRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        fileRow.setBackground(new Color(28, 28, 42));
        fileRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        fileRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JLabel fileLabel = new JLabel("File:");
        fileLabel.setForeground(new Color(180, 210, 255));
        fileLabel.setFont(new Font("Arial", Font.BOLD, 13));

        JTextField filePath = new JTextField("Koi file select nahi", 36);
        filePath.setEditable(false);
        filePath.setBackground(new Color(50, 50, 68));
        filePath.setForeground(new Color(200, 200, 200));
        filePath.setFont(new Font("Monospaced", Font.PLAIN, 12));
        filePath.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JButton browseBtn = makeBtn("File Browse Karo", new Color(70, 70, 120));

        fileRow.add(fileLabel);
        fileRow.add(filePath);
        fileRow.add(browseBtn);
        center.add(fileRow);
        center.add(Box.createVerticalStrut(8));

        // ── OR label ──
        JLabel orLabel = new JLabel("── ya neeche seedha text likho ──");
        orLabel.setForeground(new Color(110, 110, 150));
        orLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        orLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(orLabel);
        center.add(Box.createVerticalStrut(6));

        // ── Input Area ──
        JTextArea inputArea = new JTextArea(4, 50);
        inputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        inputArea.setBackground(new Color(50, 50, 68));
        inputArea.setForeground(Color.WHITE);
        inputArea.setCaretColor(Color.WHITE);
        inputArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        inputArea.setLineWrap(true);
        JScrollPane inputScroll = new JScrollPane(inputArea);
        inputScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        inputScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));
        center.add(inputScroll);
        center.add(Box.createVerticalStrut(12));

        // ── Buttons ──
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnRow.setBackground(new Color(28, 28, 42));
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton compressBtn   = makeBtn("Compress",         new Color(46, 117, 182));
        JButton decompressBtn = makeBtn("Decompress",       new Color(0, 120, 90));
        JButton saveBtn       = makeBtn("Output Save Karo", new Color(120, 75, 0));
        JButton clearBtn      = makeBtn("Clear",            new Color(140, 45, 45));

        btnRow.add(compressBtn);
        btnRow.add(decompressBtn);
        btnRow.add(saveBtn);
        btnRow.add(clearBtn);
        center.add(btnRow);
        center.add(Box.createVerticalStrut(12));

        // ── Output Area ──
        JLabel outLabel = new JLabel("Output:");
        outLabel.setForeground(new Color(180, 210, 255));
        outLabel.setFont(new Font("Arial", Font.BOLD, 13));
        outLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(outLabel);
        center.add(Box.createVerticalStrut(6));

        JTextArea outputArea = new JTextArea(14, 50);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        outputArea.setBackground(new Color(18, 18, 30));
        outputArea.setForeground(new Color(100, 225, 145));
        outputArea.setEditable(false);
        outputArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        outputArea.setLineWrap(true);
        JScrollPane outputScroll = new JScrollPane(outputArea);
        outputScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(outputScroll);

        frame.add(center, BorderLayout.CENTER);

        // ── Footer ──
        JLabel footer = new JLabel("M Ahmad  |  L1F24BSSE0345  |  University of the Punjab", SwingConstants.CENTER);
        footer.setForeground(new Color(110, 110, 150));
        footer.setFont(new Font("Arial", Font.PLAIN, 11));
        footer.setBorder(BorderFactory.createEmptyBorder(6, 0, 8, 0));
        frame.add(footer, BorderLayout.SOUTH);


        browseBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle("Text File Select Karo");

                int result = chooser.showOpenDialog(frame);

                if (result == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = chooser.getSelectedFile();
                    filePath.setText(selectedFile.getAbsolutePath());

                    try {
                        String content = readFile(selectedFile);
                        inputArea.setText(content);
                        outputArea.setText(
                                "File load ho gayi!\n" +
                                        "Naam : " + selectedFile.getName() + "\n" +
                                        "Size : " + selectedFile.length() + " bytes\n\n" +
                                        "Ab 'Compress' button dabao."
                        );
                    } catch (IOException ex) {
                        outputArea.setText("File read error: " + ex.getMessage());
                    }
                }
            }
        });


        compressBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String text = inputArea.getText().trim();

                if (text.isEmpty()) {
                    outputArea.setText("Pehle koi text likho ya file load karo!");
                    return;
                }

                try {
                    String result = compress(text);
                    outputArea.setText("======== COMPRESS RESULT ========\n\n" + result);
                } catch (Exception ex) {
                    outputArea.setText("Error: " + ex.getMessage());
                }
            }
        });

        // ── DECOMPRESS BUTTON ACTION ──
        decompressBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    String result = decompressLast();
                    outputArea.setText("======== DECOMPRESS RESULT ========\n\n" + result);
                } catch (Exception ex) {
                    outputArea.setText("Error: " + ex.getMessage());
                }
            }
        });

        // ── SAVE BUTTON ACTION ──
        saveBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String outputText = outputArea.getText();

                if (outputText.isEmpty()) {
                    outputArea.setText("Pehle compress karo, phir save karo!");
                    return;
                }

                JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle("Output File Save Karo");
                chooser.setSelectedFile(new File("compressed_output.txt"));

                int result = chooser.showSaveDialog(frame);

                if (result == JFileChooser.APPROVE_OPTION) {
                    File saveFile = chooser.getSelectedFile();
                    try {
                        saveFile(saveFile, outputText);
                        outputArea.setText(
                                "File save ho gayi!\n" +
                                        "Path: " + saveFile.getAbsolutePath()
                        );
                    } catch (IOException ex) {
                        outputArea.setText("Save error: " + ex.getMessage());
                    }
                }
            }
        });

        // ── CLEAR BUTTON ACTION ──
        clearBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                inputArea.setText("");
                outputArea.setText("");
                filePath.setText("Koi file select nahi");
                lastEncoded = "";
                lastCodeMap.clear();
            }
        });

        frame.setLocationRelativeTo(null); // screen ke center mein
        frame.setVisible(true);
    }

    // ── Button Helper ──
    static JButton makeBtn(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}

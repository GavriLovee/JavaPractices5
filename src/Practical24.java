import java.awt.BorderLayout;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.JFileChooser;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class Practical24 {
    public static void main(String[] args) {
        task1();
        task2();
        if (!GraphicsEnvironment.isHeadless()) {
            task3();
        }
    }

    // # задание 1
    public static void task1() {
        ComplexAbstractFactory factory = new ConcreteFactory();
        Complex empty = factory.createComplex();
        Complex value = factory.createComplex(3, 4);
        ensure(empty.getReal() == 0 && empty.getImaginary() == 0);
        ensure(value.getReal() == 3 && value.getImaginary() == 4);
        ensure("3 + 4i".equals(value.toString()));
    }

    // # задание 2
    public static void task2() {
        AbstractChairFactory factory = new ChairFactory();
        Client client = new Client();
        client.sit(factory.createVictorianChair());
        ensure(client.getChair() instanceof VictorianChair);
        ensure(factory.createFunctionalChair().sum(2, 3) == 5);
        ensure(factory.createMagicChair().doMagic().contains("magic"));
    }

    // # задание 3
    public static void task3() {
        CreateTextDocument factory = new CreateTextDocument();
        EditorModel model = new EditorModel(factory);
        model.newDocument();
        model.setText("Text editor");
        ensure("Text editor".equals(model.getText()));
        SwingUtilities.invokeLater(() -> {
            EditorView view = new EditorView();
            new EditorController(model, view);
            view.setVisible(true);
        });
    }

    private static void ensure(boolean condition) {
        if (!condition) {
            throw new AssertionError("Design pattern condition failed");
        }
    }

    interface ComplexAbstractFactory {
        Complex createComplex();

        Complex createComplex(int real, int imaginary);
    }

    static final class ConcreteFactory implements ComplexAbstractFactory {
        @Override
        public Complex createComplex() {
            return new Complex(0, 0);
        }

        @Override
        public Complex createComplex(int real, int imaginary) {
            return new Complex(real, imaginary);
        }
    }

    static final class Complex {
        private final int real;
        private final int imaginary;

        Complex(int real, int imaginary) {
            this.real = real;
            this.imaginary = imaginary;
        }

        int getReal() {
            return real;
        }

        int getImaginary() {
            return imaginary;
        }

        @Override
        public String toString() {
            if (imaginary == 0) {
                return Integer.toString(real);
            }
            if (imaginary < 0) {
                return real + " - " + Math.abs(imaginary) + "i";
            }
            return real + " + " + imaginary + "i";
        }
    }

    interface Chair {
        String description();
    }

    static final class VictorianChair implements Chair {
        private final int age;

        VictorianChair() {
            this(100);
        }

        VictorianChair(int age) {
            this.age = age;
        }

        int getAge() {
            return age;
        }

        @Override
        public String description() {
            return "Victorian chair";
        }
    }

    static final class MagicChair implements Chair {
        String doMagic() {
            return "magic chair is ready";
        }

        @Override
        public String description() {
            return "Magic chair";
        }
    }

    static final class FunctionalChair implements Chair {
        int sum(int first, int second) {
            return first + second;
        }

        @Override
        public String description() {
            return "Functional chair";
        }
    }

    interface AbstractChairFactory {
        VictorianChair createVictorianChair();

        MagicChair createMagicChair();

        FunctionalChair createFunctionalChair();
    }

    static final class ChairFactory implements AbstractChairFactory {
        @Override
        public VictorianChair createVictorianChair() {
            return new VictorianChair();
        }

        @Override
        public MagicChair createMagicChair() {
            return new MagicChair();
        }

        @Override
        public FunctionalChair createFunctionalChair() {
            return new FunctionalChair();
        }
    }

    static final class Client {
        private Chair chair;

        void sit(Chair chair) {
            this.chair = chair;
        }

        Chair getChair() {
            return chair;
        }
    }

    interface IDocument {
        String getText();

        void setText(String text);

        Path getPath();

        void save(Path path) throws IOException;
    }

    interface ICreateDocument {
        IDocument createNew();

        IDocument createOpen(Path path) throws IOException;
    }

    static final class TextDocument implements IDocument {
        private String text;
        private Path path;

        TextDocument() {
            this("", null);
        }

        TextDocument(String text, Path path) {
            this.text = text;
            this.path = path;
        }

        @Override
        public String getText() {
            return text;
        }

        @Override
        public void setText(String text) {
            this.text = text == null ? "" : text;
        }

        @Override
        public Path getPath() {
            return path;
        }

        @Override
        public void save(Path path) throws IOException {
            Files.writeString(path, text);
            this.path = path;
        }
    }

    static final class CreateTextDocument implements ICreateDocument {
        @Override
        public IDocument createNew() {
            return new TextDocument();
        }

        @Override
        public IDocument createOpen(Path path) throws IOException {
            return new TextDocument(Files.readString(path), path);
        }
    }

    static final class EditorModel {
        private final ICreateDocument factory;
        private IDocument document;

        EditorModel(ICreateDocument factory) {
            this.factory = factory;
        }

        void newDocument() {
            document = factory.createNew();
        }

        void open(Path path) throws IOException {
            document = factory.createOpen(path);
        }

        void save(Path path) throws IOException {
            document.save(path);
        }

        String getText() {
            return document == null ? "" : document.getText();
        }

        void setText(String text) {
            if (document == null) {
                newDocument();
            }
            document.setText(text);
        }

        Path getPath() {
            return document == null ? null : document.getPath();
        }
    }

    static final class EditorView extends JFrame {
        private static final long serialVersionUID = 1L;
        private final JTextArea textArea = new JTextArea();
        private final JMenuItem newItem = new JMenuItem("New");
        private final JMenuItem openItem = new JMenuItem("Open");
        private final JMenuItem saveItem = new JMenuItem("Save");
        private final JMenuItem exitItem = new JMenuItem("Exit");

        EditorView() {
            setTitle("Text editor");
            setSize(700, 500);
            setLocationByPlatform(true);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            JMenu fileMenu = new JMenu("File");
            fileMenu.add(newItem);
            fileMenu.add(openItem);
            fileMenu.add(saveItem);
            fileMenu.addSeparator();
            fileMenu.add(exitItem);
            JMenuBar menuBar = new JMenuBar();
            menuBar.add(fileMenu);
            setJMenuBar(menuBar);
            add(new JScrollPane(textArea), BorderLayout.CENTER);
        }

        void addActionListener(ActionListener listener) {
            newItem.addActionListener(listener);
            openItem.addActionListener(listener);
            saveItem.addActionListener(listener);
            exitItem.addActionListener(listener);
        }

        String getText() {
            return textArea.getText();
        }

        void setText(String text) {
            textArea.setText(text);
        }

        Path chooseFile(boolean save) {
            JFileChooser chooser = new JFileChooser();
            int result = save ? chooser.showSaveDialog(this) : chooser.showOpenDialog(this);
            return result == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile().toPath() : null;
        }

        void showError(String message) {
            JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static final class EditorController implements ActionListener {
        private final EditorModel model;
        private final EditorView view;

        EditorController(EditorModel model, EditorView view) {
            this.model = model;
            this.view = view;
            view.addActionListener(this);
            view.setText(model.getText());
        }

        @Override
        public void actionPerformed(ActionEvent event) {
            String command = event.getActionCommand();
            try {
                if ("New".equals(command)) {
                    model.newDocument();
                    view.setText(model.getText());
                } else if ("Open".equals(command)) {
                    Path path = view.chooseFile(false);
                    if (path != null) {
                        model.open(path);
                        view.setText(model.getText());
                    }
                } else if ("Save".equals(command)) {
                    model.setText(view.getText());
                    Path path = model.getPath();
                    if (path == null) {
                        path = view.chooseFile(true);
                    }
                    if (path != null) {
                        model.save(path);
                    }
                } else if ("Exit".equals(command)) {
                    view.dispose();
                }
            } catch (IOException exception) {
                view.showError(exception.getMessage());
            }
        }
    }
}

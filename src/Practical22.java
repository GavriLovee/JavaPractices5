import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.GraphicsEnvironment;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayDeque;
import java.util.Deque;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class Practical22 {
    public static void main(String[] args) {
        task1();
        task2Tests();
        if (!GraphicsEnvironment.isHeadless() && hasGuiFlag(args)) {
            task2();
        }
    }

    private static boolean hasGuiFlag(String[] args) {
        for (String arg : args) {
            if ("--gui".equals(arg)) {
                return true;
            }
        }
        return false;
    }

    // # задание 1
    public static double task1() {
        return RpnCalculator.evaluate("2 3 * 4 5 * +");
    }

    // # задание 2
    public static void task2() {
        SwingUtilities.invokeLater(() -> {
            CalculatorModel model = new CalculatorModel();
            CalculatorView view = new CalculatorView();
            new CalculatorController(model, view);
            view.setVisible(true);
        });
    }

    // # задание 2
    public static void task2Tests() {
        assertEquals(5.0, RpnCalculator.evaluate("2 3 +"));
        assertEquals(26.0, RpnCalculator.evaluate("2 3 * 4 5 * +"));
        assertEquals(2.0 / -31.0, RpnCalculator.evaluate("2 3 4 5 6 * + - /"));
        expectFailure("1 2 + *");
        expectFailure("1 0 /");
        expectFailure("1 2");
        expectFailure("");
    }

    private static void assertEquals(double expected, double actual) {
        if (Double.compare(expected, actual) != 0) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }

    private static void expectFailure(String expression) {
        try {
            RpnCalculator.evaluate(expression);
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expression must be rejected: " + expression);
    }

    static final class RpnCalculator {
        private RpnCalculator() {
        }

        static double evaluate(String expression) {
            if (expression == null || expression.isBlank()) {
                throw new IllegalArgumentException("Expression is empty");
            }
            Deque<Double> stack = new ArrayDeque<>();
            String[] tokens = expression.trim().split("\\s+");
            for (String token : tokens) {
                if (isOperator(token)) {
                    if (stack.size() < 2) {
                        throw new IllegalArgumentException("Cannot pop from an empty stack");
                    }
                    double right = stack.pop();
                    double left = stack.pop();
                    if ("/".equals(token) && right == 0.0) {
                        throw new IllegalArgumentException("Division by zero");
                    }
                    stack.push(apply(left, right, token));
                } else {
                    try {
                        stack.push(Double.parseDouble(token));
                    } catch (NumberFormatException exception) {
                        throw new IllegalArgumentException("Invalid token: " + token);
                    }
                }
            }
            if (stack.size() != 1) {
                throw new IllegalArgumentException("The expression must leave one value on the stack");
            }
            return stack.pop();
        }

        private static boolean isOperator(String token) {
            return "+".equals(token) || "-".equals(token) || "*".equals(token) || "/".equals(token);
        }

        private static double apply(double left, double right, String operator) {
            return switch (operator) {
                case "+" -> left + right;
                case "-" -> left - right;
                case "*" -> left * right;
                case "/" -> left / right;
                default -> throw new IllegalArgumentException("Unknown operator: " + operator);
            };
        }
    }

    static final class CalculatorModel {
        double calculate(String expression) {
            return RpnCalculator.evaluate(expression);
        }
    }

    static final class CalculatorView extends JFrame {
        private static final long serialVersionUID = 1L;
        private final JTextField expression = new JTextField();
        private final JLabel result = new JLabel(" ");
        private final ArrayDeque<JButton> buttons = new ArrayDeque<>();

        CalculatorView() {
            setTitle("RPN Calculator");
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            setSize(360, 300);
            setLocationByPlatform(true);
            JPanel root = new JPanel(new BorderLayout(8, 8));
            root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            root.add(expression, BorderLayout.NORTH);
            root.add(result, BorderLayout.SOUTH);
            JPanel keypad = new JPanel(new GridLayout(4, 4, 4, 4));
            String[] keys = {"7", "8", "9", "/", "4", "5", "6", "*", "1", "2", "3", "-", "0", ".", "C", "+"};
            for (String key : keys) {
                JButton button = new JButton(key);
                button.setActionCommand(key);
                buttons.add(button);
                keypad.add(button);
            }
            JButton equals = new JButton("=");
            equals.setActionCommand("=");
            buttons.add(equals);
            keypad.add(equals);
            root.add(keypad, BorderLayout.CENTER);
            setContentPane(root);
        }

        void addButtonListener(ActionListener listener) {
            for (JButton button : buttons) {
                button.addActionListener(listener);
            }
        }

        String getExpression() {
            return expression.getText();
        }

        void append(String value) {
            expression.setText(expression.getText() + value);
        }

        void clear() {
            expression.setText("");
            result.setText(" ");
        }

        void showResult(String value) {
            result.setText(value);
        }
    }

    static final class CalculatorController implements ActionListener {
        private final CalculatorModel model;
        private final CalculatorView view;

        CalculatorController(CalculatorModel model, CalculatorView view) {
            this.model = model;
            this.view = view;
            view.addButtonListener(this);
        }

        @Override
        public void actionPerformed(ActionEvent event) {
            String command = event.getActionCommand();
            if ("C".equals(command)) {
                view.clear();
            } else if ("=".equals(command)) {
                try {
                    view.showResult(Double.toString(model.calculate(view.getExpression())));
                } catch (IllegalArgumentException exception) {
                    view.showResult(exception.getMessage());
                }
            } else if (".".equals(command)) {
                view.append(".");
            } else if ("+".equals(command) || "-".equals(command) || "*".equals(command) || "/".equals(command)) {
                view.append(" " + command + " ");
            } else {
                view.append(command);
            }
        }
    }
}

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

public class Practical23 {
    public static void main(String[] args) {
        task1();
        task2();
        task3(args);
        task4();
    }

    // # задание 1
    public static void task1() {
        ArrayQueueModule.clear();
        ArrayQueueModule.enqueue("first");
        ArrayQueueModule.enqueue("second");
        ensure("first".equals(ArrayQueueModule.element()));
        ensure("first".equals(ArrayQueueModule.dequeue()));
        ensure(ArrayQueueModule.size() == 1);

        ArrayQueueADT adt = new ArrayQueueADT();
        ArrayQueueADT.enqueue(adt, 1);
        ArrayQueueADT.enqueue(adt, 2);
        ensure(ArrayQueueADT.dequeue(adt).equals(1));
        ensure(ArrayQueueADT.element(adt).equals(2));
        ensure(ArrayQueueADT.size(adt) == 1);

        ArrayQueue queue = new ArrayQueue();
        queue.enqueue(10);
        queue.enqueue(20);
        ensure(queue.dequeue().equals(10));
        ensure(queue.element().equals(20));
        queue.clear();
        ensure(queue.isEmpty());
    }

    // # задание 2
    public static void task2() {
        Queue queue = new LinkedQueue();
        queue.enqueue("A");
        queue.enqueue("B");
        ensure(queue.size() == 2);
        ensure("A".equals(queue.dequeue()));
        ensure("B".equals(queue.element()));
        queue.clear();
        ensure(queue.isEmpty());

        ArrayQueue arrayQueue = new ArrayQueue(2);
        arrayQueue.enqueue(1);
        arrayQueue.enqueue(2);
        arrayQueue.dequeue();
        arrayQueue.enqueue(3);
        ensure(arrayQueue.element().equals(2));
        ensure(arrayQueue.dequeue().equals(2));
        ensure(arrayQueue.dequeue().equals(3));
    }

    // # задание 3
    public static void task3(String[] args) {
        Expression expression = new Add(
                new Subtract(
                        new Multiply(new Variable("x"), new Variable("x")),
                        new Multiply(new Const(2), new Variable("x"))),
                new Const(1));
        int value;
        try {
            value = args.length == 0 ? 5 : Integer.parseInt(args[0]);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("x must be an integer", exception);
        }
        ensure(expression.evaluate(value) == (value - 1) * (value - 1));
    }

    // # задание 4
    public static void task4() {
        String source = "1000000*x*x*x*x*x/(x-1)";
        try {
            TripleExpression expression = new ExpressionParser().parse(source);
            for (int x = 0; x <= 10; x++) {
                String result;
                try {
                    result = Integer.toString(expression.evaluate(x, 0, 0));
                } catch (EvaluationException exception) {
                    result = exception.getMessage();
                }
                System.out.println(x + " " + result);
            }
        } catch (ParseException exception) {
            System.out.println(exception.getMessage());
        }
    }

    private static void ensure(boolean condition) {
        if (!condition) {
            throw new AssertionError("Queue or expression condition failed");
        }
    }

    static final class ArrayQueueModule {
        private static Object[] elements = new Object[16];
        private static int head;
        private static int size;

        private ArrayQueueModule() {
        }

        static void enqueue(Object element) {
            Objects.requireNonNull(element);
            ensureCapacity(size + 1);
            elements[(head + size) % elements.length] = element;
            size++;
            checkState();
        }

        static Object element() {
            checkNotEmpty();
            return elements[head];
        }

        static Object dequeue() {
            checkNotEmpty();
            Object result = elements[head];
            elements[head] = null;
            head = (head + 1) % elements.length;
            size--;
            checkState();
            return result;
        }

        static int size() {
            return size;
        }

        static boolean isEmpty() {
            return size == 0;
        }

        static void clear() {
            Arrays.fill(elements, null);
            head = 0;
            size = 0;
            checkState();
        }

        private static void ensureCapacity(int required) {
            if (required <= elements.length) {
                return;
            }
            Object[] next = new Object[elements.length * 2];
            for (int i = 0; i < size; i++) {
                next[i] = elements[(head + i) % elements.length];
            }
            elements = next;
            head = 0;
        }

        private static void checkNotEmpty() {
            if (isEmpty()) {
                throw new NoSuchElementException("Queue is empty");
            }
        }

        private static void checkState() {
            if (size < 0 || size > elements.length || head < 0 || head >= elements.length) {
                throw new IllegalStateException("Queue invariant is violated");
            }
        }
    }

    static final class ArrayQueueADT {
        private Object[] elements = new Object[16];
        private int head;
        private int size;

        static void enqueue(ArrayQueueADT queue, Object element) {
            Objects.requireNonNull(queue);
            Objects.requireNonNull(element);
            queue.ensureCapacity(queue.size + 1);
            queue.elements[(queue.head + queue.size) % queue.elements.length] = element;
            queue.size++;
            queue.checkState();
        }

        static Object element(ArrayQueueADT queue) {
            Objects.requireNonNull(queue);
            queue.checkNotEmpty();
            return queue.elements[queue.head];
        }

        static Object dequeue(ArrayQueueADT queue) {
            Objects.requireNonNull(queue);
            queue.checkNotEmpty();
            Object result = queue.elements[queue.head];
            queue.elements[queue.head] = null;
            queue.head = (queue.head + 1) % queue.elements.length;
            queue.size--;
            queue.checkState();
            return result;
        }

        static int size(ArrayQueueADT queue) {
            Objects.requireNonNull(queue);
            return queue.size;
        }

        static boolean isEmpty(ArrayQueueADT queue) {
            Objects.requireNonNull(queue);
            return queue.size == 0;
        }

        static void clear(ArrayQueueADT queue) {
            Objects.requireNonNull(queue);
            Arrays.fill(queue.elements, null);
            queue.head = 0;
            queue.size = 0;
            queue.checkState();
        }

        private void ensureCapacity(int required) {
            if (required <= elements.length) {
                return;
            }
            Object[] next = new Object[elements.length * 2];
            for (int i = 0; i < size; i++) {
                next[i] = elements[(head + i) % elements.length];
            }
            elements = next;
            head = 0;
        }

        private void checkNotEmpty() {
            if (isEmpty(this)) {
                throw new NoSuchElementException("Queue is empty");
            }
        }

        private void checkState() {
            if (size < 0 || size > elements.length || head < 0 || head >= elements.length) {
                throw new IllegalStateException("Queue invariant is violated");
            }
        }
    }

    interface Queue {
        void enqueue(Object element);

        Object element();

        Object dequeue();

        int size();

        boolean isEmpty();

        void clear();
    }

    static abstract class AbstractQueue implements Queue {
        protected int size;

        @Override
        public final void enqueue(Object element) {
            Objects.requireNonNull(element);
            enqueueInternal(element);
            size++;
            checkState();
        }

        @Override
        public final Object element() {
            checkNotEmpty();
            return elementInternal();
        }

        @Override
        public final Object dequeue() {
            checkNotEmpty();
            Object result = dequeueInternal();
            size--;
            checkState();
            return result;
        }

        @Override
        public final int size() {
            return size;
        }

        @Override
        public final boolean isEmpty() {
            return size == 0;
        }

        @Override
        public final void clear() {
            clearInternal();
            size = 0;
            checkState();
        }

        protected abstract void enqueueInternal(Object element);

        protected abstract Object elementInternal();

        protected abstract Object dequeueInternal();

        protected abstract void clearInternal();

        protected abstract void checkState();

        private void checkNotEmpty() {
            if (isEmpty()) {
                throw new NoSuchElementException("Queue is empty");
            }
        }
    }

    static final class ArrayQueue extends AbstractQueue {
        private Object[] elements;
        private int head;

        ArrayQueue() {
            this(16);
        }

        ArrayQueue(int capacity) {
            if (capacity < 1) {
                throw new IllegalArgumentException("Capacity must be positive");
            }
            elements = new Object[capacity];
        }

        @Override
        protected void enqueueInternal(Object element) {
            ensureCapacity(size + 1);
            elements[(head + size) % elements.length] = element;
        }

        @Override
        protected Object elementInternal() {
            return elements[head];
        }

        @Override
        protected Object dequeueInternal() {
            Object result = elements[head];
            elements[head] = null;
            head = (head + 1) % elements.length;
            return result;
        }

        @Override
        protected void clearInternal() {
            Arrays.fill(elements, null);
            head = 0;
        }

        @Override
        protected void checkState() {
            if (size < 0 || size > elements.length || head < 0 || head >= elements.length) {
                throw new IllegalStateException("Queue invariant is violated");
            }
        }

        private void ensureCapacity(int required) {
            if (required <= elements.length) {
                return;
            }
            Object[] next = new Object[elements.length * 2];
            for (int i = 0; i < size; i++) {
                next[i] = elements[(head + i) % elements.length];
            }
            elements = next;
            head = 0;
        }
    }

    static final class LinkedQueue extends AbstractQueue {
        private Node head;
        private Node tail;

        @Override
        protected void enqueueInternal(Object element) {
            Node node = new Node(element);
            if (tail == null) {
                head = node;
            } else {
                tail.next = node;
            }
            tail = node;
        }

        @Override
        protected Object elementInternal() {
            return head.value;
        }

        @Override
        protected Object dequeueInternal() {
            Object result = head.value;
            head = head.next;
            if (head == null) {
                tail = null;
            }
            return result;
        }

        @Override
        protected void clearInternal() {
            head = null;
            tail = null;
        }

        @Override
        protected void checkState() {
            if ((size == 0) != (head == null && tail == null)) {
                throw new IllegalStateException("Queue invariant is violated");
            }
            if (size > 0 && (head == null || tail == null)) {
                throw new IllegalStateException("Queue invariant is violated");
            }
        }

        private static final class Node {
            private final Object value;
            private Node next;

            private Node(Object value) {
                this.value = value;
            }
        }
    }

    interface Expression {
        int evaluate(int x);
    }

    static final class Const implements Expression {
        private final int value;

        Const(int value) {
            this.value = value;
        }

        @Override
        public int evaluate(int x) {
            return value;
        }
    }

    static final class Variable implements Expression {
        private final String name;

        Variable(String name) {
            this.name = Objects.requireNonNull(name);
        }

        @Override
        public int evaluate(int x) {
            return x;
        }
    }

    static abstract class BinaryExpression implements Expression {
        private final Expression left;
        private final Expression right;

        BinaryExpression(Expression left, Expression right) {
            this.left = Objects.requireNonNull(left);
            this.right = Objects.requireNonNull(right);
        }

        @Override
        public final int evaluate(int x) {
            return apply(left.evaluate(x), right.evaluate(x));
        }

        protected abstract int apply(int left, int right);
    }

    static final class Add extends BinaryExpression {
        Add(Expression left, Expression right) {
            super(left, right);
        }

        @Override
        protected int apply(int left, int right) {
            return left + right;
        }
    }

    static final class Subtract extends BinaryExpression {
        Subtract(Expression left, Expression right) {
            super(left, right);
        }

        @Override
        protected int apply(int left, int right) {
            return left - right;
        }
    }

    static final class Multiply extends BinaryExpression {
        Multiply(Expression left, Expression right) {
            super(left, right);
        }

        @Override
        protected int apply(int left, int right) {
            return left * right;
        }
    }

    static final class Divide extends BinaryExpression {
        Divide(Expression left, Expression right) {
            super(left, right);
        }

        @Override
        protected int apply(int left, int right) {
            return left / right;
        }
    }

    interface TripleExpression {
        int evaluate(int x, int y, int z) throws EvaluationException;
    }

    static final class Const3 implements TripleExpression {
        private final int value;

        Const3(int value) {
            this.value = value;
        }

        @Override
        public int evaluate(int x, int y, int z) {
            return value;
        }
    }

    static final class Variable3 implements TripleExpression {
        private final char name;

        Variable3(char name) {
            this.name = name;
        }

        @Override
        public int evaluate(int x, int y, int z) {
            return switch (name) {
                case 'x' -> x;
                case 'y' -> y;
                case 'z' -> z;
                default -> throw new EvaluationException("Unknown variable: " + name);
            };
        }
    }

    static final class Negate3 implements TripleExpression {
        private final TripleExpression expression;

        Negate3(TripleExpression expression) {
            this.expression = expression;
        }

        @Override
        public int evaluate(int x, int y, int z) throws EvaluationException {
            return Arithmetic.negate(expression.evaluate(x, y, z));
        }
    }

    static final class Binary3 implements TripleExpression {
        private final TripleExpression left;
        private final TripleExpression right;
        private final char operation;

        Binary3(TripleExpression left, TripleExpression right, char operation) {
            this.left = left;
            this.right = right;
            this.operation = operation;
        }

        @Override
        public int evaluate(int x, int y, int z) throws EvaluationException {
            int leftValue = left.evaluate(x, y, z);
            int rightValue = right.evaluate(x, y, z);
            return switch (operation) {
                case '+' -> Arithmetic.add(leftValue, rightValue);
                case '-' -> Arithmetic.subtract(leftValue, rightValue);
                case '*' -> Arithmetic.multiply(leftValue, rightValue);
                case '/' -> Arithmetic.divide(leftValue, rightValue);
                default -> throw new EvaluationException("Unknown operation: " + operation);
            };
        }
    }

    static final class ExpressionParser {
        TripleExpression parse(String source) throws ParseException {
            if (source == null) {
                throw new ParseException("Expression is null");
            }
            Parser parser = new Parser(source);
            return parser.parse();
        }
    }

    static final class Parser {
        private final String source;
        private int position;

        Parser(String source) {
            this.source = source;
        }

        TripleExpression parse() throws ParseException {
            TripleExpression result = parseAddSub();
            skipSpaces();
            if (position != source.length()) {
                throw error("Unexpected character");
            }
            return result;
        }

        private TripleExpression parseAddSub() throws ParseException {
            TripleExpression result = parseMulDiv();
            while (true) {
                skipSpaces();
                if (match('+')) {
                    result = new Binary3(result, parseMulDiv(), '+');
                } else if (match('-')) {
                    result = new Binary3(result, parseMulDiv(), '-');
                } else {
                    return result;
                }
            }
        }

        private TripleExpression parseMulDiv() throws ParseException {
            TripleExpression result = parseUnary();
            while (true) {
                skipSpaces();
                if (match('*')) {
                    result = new Binary3(result, parseUnary(), '*');
                } else if (match('/')) {
                    result = new Binary3(result, parseUnary(), '/');
                } else {
                    return result;
                }
            }
        }

        private TripleExpression parseUnary() throws ParseException {
            skipSpaces();
            if (match('-')) {
                skipSpaces();
                if (position < source.length() && Character.isDigit(source.charAt(position))) {
                    long value = readNumber(2147483648L);
                    if (value == 2147483648L) {
                        return new Const3(Integer.MIN_VALUE);
                    }
                    return new Const3((int) -value);
                }
                return new Negate3(parseUnary());
            }
            if (position < source.length() && Character.isDigit(source.charAt(position))) {
                return new Const3((int) readNumber(2147483647L));
            }
            if (position < source.length() && source.charAt(position) == '(') {
                position++;
                TripleExpression result = parseAddSub();
                skipSpaces();
                if (!match(')')) {
                    throw error("Missing closing parenthesis");
                }
                return result;
            }
            if (position < source.length() && isVariable(source.charAt(position))) {
                return new Variable3(source.charAt(position++));
            }
            throw error("Expected number, variable or parenthesized expression");
        }

        private long readNumber(long limit) throws ParseException {
            long value = 0;
            int start = position;
            while (position < source.length() && Character.isDigit(source.charAt(position))) {
                value = value * 10 + source.charAt(position++) - '0';
                if (value > limit) {
                    throw error("Integer constant is out of range");
                }
            }
            if (start == position) {
                throw error("Expected integer constant");
            }
            return value;
        }

        private boolean match(char expected) {
            if (position < source.length() && source.charAt(position) == expected) {
                position++;
                return true;
            }
            return false;
        }

        private void skipSpaces() {
            while (position < source.length() && Character.isWhitespace(source.charAt(position))) {
                position++;
            }
        }

        private boolean isVariable(char value) {
            return value == 'x' || value == 'y' || value == 'z';
        }

        private ParseException error(String message) {
            return new ParseException(message + " at position " + position);
        }
    }

    static final class Arithmetic {
        private Arithmetic() {
        }

        static int add(int left, int right) {
            return checked((long) left + right);
        }

        static int subtract(int left, int right) {
            return checked((long) left - right);
        }

        static int multiply(int left, int right) {
            return checked((long) left * right);
        }

        static int divide(int left, int right) {
            if (right == 0) {
                throw new EvaluationException("division by zero");
            }
            if (left == Integer.MIN_VALUE && right == -1) {
                throw new EvaluationException("overflow");
            }
            return left / right;
        }

        static int negate(int value) {
            if (value == Integer.MIN_VALUE) {
                throw new EvaluationException("overflow");
            }
            return -value;
        }

        private static int checked(long value) {
            if (value < Integer.MIN_VALUE || value > Integer.MAX_VALUE) {
                throw new EvaluationException("overflow");
            }
            return (int) value;
        }
    }

    static final class ParseException extends Exception {
        private static final long serialVersionUID = 1L;

        ParseException(String message) {
            super(message);
        }
    }

    static final class EvaluationException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        EvaluationException(String message) {
            super(message);
        }
    }
}

class Main {
    public static void main(String[] args) {
        Practical23.task3(args);
    }
}

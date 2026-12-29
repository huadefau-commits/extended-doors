package com.github.modelextension.client;

import java.util.ArrayDeque;
import java.util.Deque;

public final class TrainDoorExtensionContext {
    private static final ThreadLocal<Deque<Context>> STACK = ThreadLocal.withInitial(ArrayDeque::new);

    private TrainDoorExtensionContext() {}

    public static void pushModelBuild(TrainNameExtension.Extension extension) {
        STACK.get().push(new Context(extension, true));
    }

    public static void pushBlockEntityRender(TrainNameExtension.Extension extension) {
        STACK.get().push(new Context(extension, false));
    }

    public static void pop() {
        Deque<Context> stack = STACK.get();
        if (!stack.isEmpty()) {
            stack.pop();
        }
        if (stack.isEmpty()) {
            STACK.remove();
        }
    }

    public static TrainNameExtension.Extension current() {
        Deque<Context> stack = STACK.get();
        return stack.isEmpty() ? TrainNameExtension.Extension.NONE : stack.peek().extension();
    }

    public static TrainNameExtension.Extension modelBuildExtension() {
        Deque<Context> stack = STACK.get();
        if (stack.isEmpty()) {
            return TrainNameExtension.Extension.NONE;
        }
        Context context = stack.peek();
        return context.stretchBakedModels() ? context.extension() : TrainNameExtension.Extension.NONE;
    }

    private record Context(TrainNameExtension.Extension extension, boolean stretchBakedModels) {}
}

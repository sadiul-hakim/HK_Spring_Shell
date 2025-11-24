package xyz.sadiulhakim;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.shell.component.ConfirmationInput;
import org.springframework.shell.component.MultiItemSelector;
import org.springframework.shell.component.MultiItemSelector.MultiItemSelectorContext;
import org.springframework.shell.component.SingleItemSelector;
import org.springframework.shell.component.SingleItemSelector.SingleItemSelectorContext;
import org.springframework.shell.component.StringInput;
import org.springframework.shell.component.support.SelectorItem;
import org.springframework.shell.standard.AbstractShellComponent;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;
import org.springframework.shell.table.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }


}

@ShellComponent
class ComponentCommands extends AbstractShellComponent {


    // 1) Text input (with optional masking)
    @ShellMethod(key = "component string", value = "String input (text/password)")
    public String stringInput(@ShellOption(defaultValue = "false") boolean mask) {
        StringInput component = new StringInput(getTerminal(), "Enter value", "default");
        component.setResourceLoader(getResourceLoader());
        component.setTemplateExecutor(getTemplateExecutor());
        if (mask) {
            component.setMaskCharacter('*');
        }
        StringInput.StringInputContext context = component.run(StringInput.StringInputContext.empty());
        return "Got value: '" + context.getResultValue() + "'";
    }


    // 2) Confirmation (yes/no)
    @ShellMethod(key = "component confirm", value = "Yes/No confirmation")
    public String confirm() {
        ConfirmationInput comp = new ConfirmationInput(getTerminal(), "Proceed?", true);
        comp.setResourceLoader(getResourceLoader());
        comp.setTemplateExecutor(getTemplateExecutor());
        ConfirmationInput.ConfirmationInputContext ctx = comp.run(ConfirmationInput.ConfirmationInputContext.empty());
        return "Confirmation: " + ctx.getResultValue();
    }


    // 3) Single select
    @ShellMethod(key = "component single", value = "Single choice selector")
    public String singleSelector() {
        SelectorItem<String> i1 = SelectorItem.of("k1", "Apple");
        SelectorItem<String> i2 = SelectorItem.of("k2", "Banana");
        List<SelectorItem<String>> items = Arrays.asList(i1, i2);
        SingleItemSelector<String, SelectorItem<String>> component = new SingleItemSelector<>(getTerminal(), items, "colors", null);
        component.setResourceLoader(getResourceLoader());
        component.setTemplateExecutor(getTemplateExecutor());
        component.setDefaultExpose(i2);
        SingleItemSelectorContext<String, SelectorItem<String>> ctx = component.run(SingleItemSelectorContext.empty());
        return "Selected: " + ctx.getResultItem().get().getItem();
    }


    // 4) Multi select
    @ShellMethod(key = "component multi", value = "Multi choice selector")
    public String multiSelector() {
        List<SelectorItem<String>> items = Arrays.asList(
                SelectorItem.of("a", "Red"),
                SelectorItem.of("b", "Green"),
                SelectorItem.of("c", "Blue")
        );
        MultiItemSelector<String, SelectorItem<String>> component = new MultiItemSelector<>(getTerminal(), items, "choose", null);
        component.setResourceLoader(getResourceLoader());
        component.setTemplateExecutor(getTemplateExecutor());
        MultiItemSelectorContext<String, SelectorItem<String>> ctx = component.run(MultiItemSelectorContext.empty());
        List<String> picked = ctx.getResultItems().stream().map(item -> item.getItem()).collect(Collectors.toList());
        return "Picked: " + picked;
    }


    // 5) Styled text + table output
    @ShellMethod(key = "show table", value = "Show a simple table")
    public String table() {
        String[][] data = new String[][]{
                {"ID", "Name"},
                {"1", "Alice"},
                {"2", "Bob"}
        };
        TableModel model = new ArrayTableModel(data);
        Table table = new TableBuilder(model).addFullBorder(BorderStyle.fancy_light).build();
// render to a string suitable for console
        int width = getTerminal().getWidth();
        return table.render(width);
    }


    // 6) Simple wizard (multi-screen flow) implemented as sequential components
    @ShellMethod(key = "wizard", value = "Simple wizard (name -> age)")
    public String wizard() {
        StringInput nameInp = new StringInput(getTerminal(), "Enter your name", "");
        nameInp.setResourceLoader(getResourceLoader());
        nameInp.setTemplateExecutor(getTemplateExecutor());
        StringInput.StringInputContext nameCtx = nameInp.run(StringInput.StringInputContext.empty());
        String name = nameCtx.getResultValue();


        StringInput ageInp = new StringInput(getTerminal(), "Enter your age", "30");
        ageInp.setResourceLoader(getResourceLoader());
        ageInp.setTemplateExecutor(getTemplateExecutor());
        StringInput.StringInputContext ageCtx = ageInp.run(StringInput.StringInputContext.empty());
        String age = ageCtx.getResultValue();


        return "Wizard result -> name: " + name + ", age: " + age;
    }


    // 7) Live updating progress (simple text-based approach)
    @ShellMethod(key = "progress demo", value = "Simple progress demo")
    public String progressDemo() throws InterruptedException {
        int total = 20;
        for (int i = 0; i <= total; i++) {
            int p = (i * 100) / total;

            // simple carriage return based progress
            System.out.print("\rProgress: [" + String.format("%3d", p) + "%] (" + i + "/" + total + ")");
            System.out.flush();

            Thread.sleep(100);
        }
        System.out.println();
        return "Progress finished";
    }


    // 8) Key handling example (listen briefly for 'q' to cancel) - very small demo
    @ShellMethod(key = "hotkey demo", value = "Hotkey demo: press 'q' quickly to quit the loop")
    public String hotkeyDemo() throws Exception {
        System.out.println("Press 'q' within 5 seconds to cancel...");
        long end = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < end) {
            if (System.in.available() > 0) {
                int ch = System.in.read();
                if (ch == 'q' || ch == 'Q') {
                    return "Detected q: aborted";
                }
            }
            Thread.sleep(50);
        }
        return "No hotkey detected";
    }


    // 9) Small custom widget demo (print a little clock 3 times)
    @ShellMethod(key = "clock demo", value = "Simple custom widget: print clock 3 times")
    public String clockDemo() throws InterruptedException {
        for (int i = 0; i < 3; i++) {
            System.out.println("Time: " + java.time.LocalTime.now().withNano(0));
            Thread.sleep(1000);
        }
        return "Clock finished";
    }
}
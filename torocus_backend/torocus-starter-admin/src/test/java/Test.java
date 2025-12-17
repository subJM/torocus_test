import org.apache.commons.lang3.RandomUtils;

import com.brsx.torocus.common.util.AES;

public class Test {


    public static void main(String[] args) throws Exception {
        
        System.out.println(RandomUtils.nextInt(10, 20));
        
        String a = "01068053949";
        System.out.println(a.startsWith("0"));
        System.out.println(a.replaceFirst("0", ""));
    }
}

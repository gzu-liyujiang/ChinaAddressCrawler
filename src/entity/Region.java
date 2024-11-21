package entity;

/**
 * @author 大定府羡民（QQ：1032694760）
 */
public class Region {
    public String code;
    public String name;
    public Integer level;
    public String levelName;
    public String parentCode;

    @SuppressWarnings("NonAsciiCharacters")
    public enum Level {
        未知(-1),
        国级(0),
        省级(1),
        地级(2),
        县级(3),
        ;

        private final int value;

        Level(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }

    }
}

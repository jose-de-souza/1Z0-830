import java.util.Locale;

/** Creates locales and reads their parts. */
public class Locales {
    public static void main(String[] args) {
        Locale french = Locale.FRENCH;
        Locale france = Locale.FRANCE;
        Locale canadianFrench = Locale.of("fr", "CA");
        Locale fromTag = Locale.forLanguageTag("fr-CA");
        Locale built = new Locale.Builder().setLanguage("fr").setRegion("CA").build();
        System.out.println(french + " " + france + " " + canadianFrench + " " + Locale.US + " " + Locale.GERMANY
                + " " + Locale.ENGLISH);
        System.out.println(canadianFrench.equals(fromTag) + " " + canadianFrench.equals(built) + " "
                + canadianFrench.equals(france) + " " + canadianFrench.toLanguageTag());

        System.out.println(canadianFrench.getLanguage() + " " + canadianFrench.getCountry() + " "
                + french.getCountry().isEmpty() + " " + canadianFrench.getDisplayLanguage(Locale.ENGLISH) + " "
                + canadianFrench.getDisplayCountry(Locale.ENGLISH) + " "
                + Locale.GERMANY.getDisplayName(Locale.ENGLISH));

        System.out.println(Locale.of("FR", "ca") + " " + Locale.of("ca", "FR") + " " + Locale.of("xx", "YY"));

        Locale.setDefault(Locale.GERMANY);
        System.out.println(Locale.getDefault() + " " + String.format("%,.2f", 1234.5) + " "
                + String.format(Locale.US, "%,.2f", 1234.5));
        Locale.setDefault(Locale.US);
        System.out.println(Locale.getDefault() + " " + String.format("%,.2f", 1234.5));
    }
}

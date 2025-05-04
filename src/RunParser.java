public class RunParser {
    public static void main(String[] args) {
        MainsParser mainsParser = new MainsParser();
        mainsParser.run();
        ActorsParser actorsParser = new ActorsParser();
        actorsParser.run();
        CastsParser castsParser = new CastsParser();
        castsParser.run();
    }
}

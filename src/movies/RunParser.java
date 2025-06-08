package movies;

public class RunParser {
    static ParserInserter inserter = new ParserInserter();

    public static void main(String[] args) {
        MainsParser mainsParser = new MainsParser(inserter);
        mainsParser.run();
        ActorsParser actorsParser = new ActorsParser(inserter);
        actorsParser.run();
        CastsParser castsParser = new CastsParser(inserter);
        castsParser.run();
    }
}

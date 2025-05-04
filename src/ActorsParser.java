import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import org.xml.sax.helpers.DefaultHandler;

public class ActorsParser extends DefaultHandler {
    List<Star> myStars;
    private String tempVal;
    private Star tempStar;
    private boolean badStar;
    private final ParserInserter inserter;

    public ActorsParser() {
        myStars = new ArrayList<>();
        inserter = new ParserInserter();
        badStar = false;
    }

    public void run() {
        parseDocument();
        inserter.addStars(myStars);
        myStars.clear();
        // System.out.println(genreToId);
//        inserter.addMovies(myStars);
//        myStars.clear();
        // printData();
    }

    private void parseDocument() {

        //get a factory
        SAXParserFactory spf = SAXParserFactory.newInstance();
        try {

            //get a new instance of parser
            SAXParser sp = spf.newSAXParser();

            //parse the file and also register this class for call backs
            sp.parse("actors63.xml", this);

        } catch (SAXException se) {
            se.printStackTrace();
        } catch (ParserConfigurationException pce) {
            pce.printStackTrace();
        } catch (IOException ie) {
            ie.printStackTrace();
        }
    }

    private void printData() {
        System.out.println("No of Stars '" + myStars.size() + "'.");

        Iterator<Star> it = myStars.iterator();
        while (it.hasNext()) {
            System.out.println(it.next().toString());
        }
    }

    //Event Handlers
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        tempVal = "";
        if (qName.equalsIgnoreCase("Actor")) {
            tempStar = new Star();
        }
    }

    public void characters(char[] ch, int start, int length) throws SAXException {
        tempVal = new String(ch, start, length);
    }

    public void endElement(String uri, String localName, String qName) throws SAXException {
        if (qName.equalsIgnoreCase("StageName")) {
            tempStar.setName(tempVal);
        } else if (qName.equalsIgnoreCase("dob")) {
            try {
                String spaceless = tempVal.trim();
                if (spaceless.equals(tempVal)) {
                    tempStar.setDob(Integer.parseInt(tempVal));
                }
                else {
                    tempStar.setDob(Integer.parseInt(spaceless));
                    badStar = true;
                    System.out.println("Invalid Element Value: DoB values should not have extraneous whitespace\nElement: <dob>\nValue: '" + tempVal + "'");
                }
            } catch (NumberFormatException e) {
                if (!tempVal.isEmpty()) {
                    if (tempVal.charAt(0) == '~') {
                        System.out.println("Invalid Element Value: DoB value has extraneous characters\nElement: <dob>\nValue: '" + tempVal + "'");
                        tempStar.setDob(Integer.parseInt(tempVal.substring(1, 5)));
                    } else if (tempVal.length() == 5 && tempVal.charAt(4) == '+') {
                        System.out.println("Invalid Element Value: DoB value has extraneous characters\nElement: <dob>\nValue: '" + tempVal + "'");
                        tempStar.setDob(Integer.parseInt(tempVal.substring(0, 4)));
                    } else if (tempVal.equals("[1]1905")) {
                        System.out.println("Invalid Element Value: DoB value has extraneous characters\nElement: <dob>\nValue: '" + tempVal + "'");
                        tempStar.setDob(1905);
                    } else  {
                        System.out.println("Invalid Element Value: DoB value is non-numerical\nElement: <dob>\nValue: '" + tempVal + "'");
                    }
                    badStar = true;
                }
            }
        } else if (qName.equalsIgnoreCase("Actor")) {
            if (tempStar.getId().equals(".") || tempStar.getName().equals(".")) {
                System.out.println("Inconsistent Star: " + tempStar.toString() + "\n");
            } else {
                if (badStar) {
                    System.out.println("Inconsistent Star: " + tempStar.toString() + "\n");
                }
                myStars.add(tempStar);
                if (myStars.size() == 75) {
                    inserter.addStars(myStars);
                    myStars.clear();
                }
            }
            badStar = false;
        }
    }

    public static void main(String[] args) {
        ActorsParser myParser = new ActorsParser();
        myParser.run();
    }
}

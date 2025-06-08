package movies;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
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
    private FileWriter fw;

    public ActorsParser(ParserInserter inserter) {
        myStars = new ArrayList<>();
        badStar = false;
        this.inserter = inserter;
        try {
            fw = new FileWriter("actorsInconsistencyReport.txt");
        } catch (IOException e) {
            System.out.println("Error writing to file");
        }
    }

    public void run() {
        parseDocument();
        inserter.addStars(myStars);
        myStars.clear();
        try {
            fw.close();
        } catch (IOException e) {
            System.out.println("Error writing to file");
        }
    }

    private void parseDocument() {
        SAXParserFactory spf = SAXParserFactory.newInstance();
        try {
            SAXParser sp = spf.newSAXParser();
            sp.parse("actors63.xml", this);
        } catch (SAXException se) {
            se.printStackTrace();
        } catch (ParserConfigurationException pce) {
            pce.printStackTrace();
        } catch (IOException ie) {
            ie.printStackTrace();
        }
    }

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
                try {
                    fw.write("Inconsistent movies.Star: " + tempStar.toString() + "\n");
                } catch(IOException e) {
                    e.printStackTrace();
                }
                System.out.println("Inconsistent movies.Star: " + tempStar.toString() + "\n");
            } else {
                if (badStar) {
                    try {
                        fw.write("Inconsistent movies.Star: " + tempStar.toString() + "\n");
                    } catch(IOException e) {
                        e.printStackTrace();
                    }
                    System.out.println("Inconsistent movies.Star: " + tempStar.toString() + "\n");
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
}

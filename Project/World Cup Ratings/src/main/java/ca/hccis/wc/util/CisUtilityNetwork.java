package ca.hccis.wc.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class CisUtilityNetwork {

    private static final Logger logger =
            LoggerFactory.getLogger(CisUtilityNetwork.class);

    /**
     * Connect to an external API and return the JSON response.
     *
     * @param urlString API endpoint
     * @return JSON response or null if the request fails
     */
    public static String connectToApi(String urlString) {

        HttpURLConnection conn = null;

        try {
            logger.info("Attempting to connect to: ***"
                    + urlString + "***");

            URL url = new URL(urlString);

            conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("GET");

            // Request headers
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "PostmanRuntime/7.43.0");

            // Connection timeouts
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            conn.connect();

            // Get the response code
            int responsecode = conn.getResponseCode();

            logger.info("HTTP Response Code: " + responsecode);

            if (responsecode != 200) {
                throw new RuntimeException(
                        "HttpResponseCode: " + responsecode);
            } else {

                String inline = "";

                // Read from the existing connection
                Scanner scanner = new Scanner(
                        conn.getInputStream(), "UTF-8");

                // Write the JSON data into a string
                while (scanner.hasNextLine()) {
                    inline += scanner.nextLine();
                }

                scanner.close();

                System.out.println(inline);

                return inline;
            }

        } catch (Exception e) {

            logger.error("Exception connecting to url: "
                    + e.getMessage());

            return null;

        } finally {

            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
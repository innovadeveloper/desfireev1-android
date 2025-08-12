package examples;

import com.desfire.ev1.communication.CardCommunication;
import com.desfire.ev1.core.DESFireEV1;
import com.desfire.ev1.core.KeyType;
import com.desfire.ev1.util.BitOp;

import java.io.IOException;

/**
 * Basic example of using the DESFire EV1 library.
 * This example shows how to implement the CardCommunication interface
 * and perform basic operations with a DESFire card.
 */
public class BasicExample {

    /**
     * Example implementation of CardCommunication interface.
     * In a real application, this would communicate with actual hardware.
     */
    static class MockCardCommunication implements CardCommunication {
        private boolean connected = true;

        @Override
        public byte[] transceive(byte[] command) throws IOException {
            // Mock implementation - in real use, this would send the command to the card
            System.out.println("Sending: " + BitOp.toHexString(command, true));
            
            // Return a mock successful response (91 00 = success)
            byte[] response = {(byte) 0x91, 0x00};
            System.out.println("Received: " + BitOp.toHexString(response, true));
            return response;
        }

        @Override
        public boolean isConnected() {
            return connected;
        }

        @Override
        public int getMaxCommandSize() {
            return 55; // DESFire max command size
        }

        @Override
        public int getMaxResponseSize() {
            return 60; // DESFire max response size
        }
    }

    public static void main(String[] args) {
        try {
            // 1. Create communication interface
            CardCommunication communication = new MockCardCommunication();
            
            // 2. Create DESFire instance
            DESFireEV1 desfire = new DESFireEV1(communication);
            desfire.setDebug(true);
            
            System.out.println("=== DESFire EV1 Library Example ===");
            
            // 3. Authentication example
            System.out.println("\n--- Authentication ---");
            byte[] defaultKey = new byte[8]; // Default DES key (all zeros)
            boolean authenticated = desfire.authenticate(defaultKey, (byte) 0x00, KeyType.DES);
            System.out.println("Authentication result: " + authenticated);
            
            // 4. Get version information
            System.out.println("\n--- Get Version ---");
            byte[] version = desfire.getVersion();
            if (version != null) {
                System.out.println("Version info: " + BitOp.toHexString(version, true));
            }
            
            // 5. Create application
            System.out.println("\n--- Create Application ---");
            byte[] applicationId = {0x01, 0x02, 0x03};
            boolean appCreated = desfire.createApplication(
                applicationId, 
                (byte) 0x0F,        // Key settings
                KeyType.DES,        // Key type
                (byte) 1            // Number of keys
            );
            System.out.println("Application created: " + appCreated);
            
            // 6. Select application
            System.out.println("\n--- Select Application ---");
            boolean appSelected = desfire.selectApplication(applicationId);
            System.out.println("Application selected: " + appSelected);
            
            // 7. Create standard data file
            System.out.println("\n--- Create Standard Data File ---");
            byte[] fileParameters = {
                0x01,                           // File ID
                0x00,                           // Communication settings (plain)
                (byte) 0xEE, (byte) 0xEE,      // Access rights
                0x20, 0x00, 0x00               // File size (32 bytes)
            };
            boolean fileCreated = desfire.createStdDataFile(fileParameters);
            System.out.println("File created: " + fileCreated);
            
            // 8. Write data to file
            System.out.println("\n--- Write Data ---");
            String testData = "Hello DESFire EV1!";
            byte[] writeParameters = new byte[7 + testData.length()];
            writeParameters[0] = 0x01;                    // File ID
            writeParameters[1] = 0x00;                    // Offset LSB
            writeParameters[2] = 0x00;                    // Offset
            writeParameters[3] = 0x00;                    // Offset MSB
            writeParameters[4] = (byte) testData.length(); // Length LSB
            writeParameters[5] = 0x00;                    // Length
            writeParameters[6] = 0x00;                    // Length MSB
            System.arraycopy(testData.getBytes(), 0, writeParameters, 7, testData.length());
            
            boolean dataWritten = desfire.writeData(writeParameters);
            System.out.println("Data written: " + dataWritten);
            
            // 9. Read data from file
            System.out.println("\n--- Read Data ---");
            byte[] readData = desfire.readData((byte) 0x01, 0, testData.length());
            if (readData != null) {
                System.out.println("Data read: " + new String(readData));
            }
            
            // 10. Create value file
            System.out.println("\n--- Create Value File ---");
            byte[] valueFileParameters = {
                0x02,                                   // File ID
                0x00,                                   // Communication settings
                (byte) 0xEE, (byte) 0xEE,              // Access rights
                0x00, 0x00, 0x00, 0x00,                // Lower limit (0)
                (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, 0x7F, // Upper limit (max int)
                0x64, 0x00, 0x00, 0x00,                // Initial value (100)
                0x01                                    // Limited credit enabled
            };
            boolean valueFileCreated = desfire.createValueFile(valueFileParameters);
            System.out.println("Value file created: " + valueFileCreated);
            
            // 11. Value file operations
            System.out.println("\n--- Value File Operations ---");
            Integer currentValue = desfire.getValue((byte) 0x02);
            System.out.println("Current value: " + currentValue);
            
            boolean credited = desfire.credit((byte) 0x02, 50);
            System.out.println("Credit 50: " + credited);
            
            boolean debited = desfire.debit((byte) 0x02, 25);
            System.out.println("Debit 25: " + debited);
            
            // 12. Get file IDs
            System.out.println("\n--- Get File IDs ---");
            byte[] fileIds = desfire.getFileIds();
            if (fileIds != null) {
                System.out.println("File IDs: " + BitOp.toHexString(fileIds, true));
            }
            
            // 13. Transaction operations
            System.out.println("\n--- Transactions ---");
            boolean committed = desfire.commitTransaction();
            System.out.println("Transaction committed: " + committed);
            
            System.out.println("\n=== Example completed successfully ===");
            
        } catch (IOException e) {
            System.err.println("Communication error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Example of all 35 DESFire commands organized by level.
     */
    public static void demonstrateAllCommands(DESFireEV1 desfire) throws IOException {
        System.out.println("\n=== All 35 DESFire EV1 Commands ===");
        
        // Security Level Commands
        System.out.println("\n--- Security Level Commands ---");
        byte[] key = new byte[8];
        desfire.authenticate(key, (byte) 0, KeyType.DES);           // AUTHENTICATE_DES_2K3DES
        desfire.authenticate(key, (byte) 0, KeyType.TKTDES);        // AUTHENTICATE_3K3DES
        // desfire.authenticate(aesKey, (byte) 0, KeyType.AES);     // AUTHENTICATE_AES
        desfire.changeKeySettings((byte) 0x0F);                     // CHANGE_KEY_SETTINGS
        desfire.changeKey((byte) 0, (byte) 0, KeyType.DES, key, key); // CHANGE_KEY
        desfire.getKeyVersion((byte) 0);                            // GET_KEY_VERSION
        
        // PICC Level Commands  
        System.out.println("\n--- PICC Level Commands ---");
        byte[] aid = {0x01, 0x02, 0x03};
        desfire.createApplication(aid, (byte) 0x0F, KeyType.DES, (byte) 1); // CREATE_APPLICATION
        desfire.deleteApplication(aid);                             // DELETE_APPLICATION
        desfire.getDFNames();                                       // GET_DF_NAMES (includes GET_APPLICATIONS_IDS)
        desfire.freeMemory();                                       // FREE_MEMORY
        desfire.selectApplication(new byte[]{0x00, 0x00, 0x00});   // SELECT_APPLICATION
        desfire.formatPicc();                                       // FORMAT_PICC
        desfire.getVersion();                                       // GET_VERSION
        desfire.getCardUID();                                       // GET_CARD_UID
        
        // Application Level Commands
        System.out.println("\n--- Application Level Commands ---");
        desfire.getFileIds();                                       // GET_FILE_IDS
        
        byte[] stdFileParams = {0x01, 0x00, (byte) 0xEE, (byte) 0xEE, 0x20, 0x00, 0x00};
        desfire.createStdDataFile(stdFileParams);                   // CREATE_STD_DATA_FILE
        desfire.createBackupDataFile(stdFileParams);                // CREATE_BACKUP_DATA_FILE
        
        byte[] valueFileParams = {0x02, 0x00, (byte) 0xEE, (byte) 0xEE, 
                                 0x00, 0x00, 0x00, 0x00, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, 0x7F,
                                 0x64, 0x00, 0x00, 0x00, 0x01};
        desfire.createValueFile(valueFileParams);                   // CREATE_VALUE_FILE
        
        byte[] recordFileParams = {0x03, 0x00, (byte) 0xEE, (byte) 0xEE, 0x10, 0x00, 0x00, 0x05, 0x00, 0x00};
        desfire.createLinearRecordFile(recordFileParams);           // CREATE_LINEAR_RECORD_FILE
        desfire.createCyclicRecordFile(recordFileParams);           // CREATE_CYCLIC_RECORD_FILE
        
        desfire.deleteFile((byte) 0x01);                           // DELETE_FILE
        
        // File Level Commands
        System.out.println("\n--- File Level Commands ---");
        desfire.readData((byte) 0x01, 0, 16);                      // READ_DATA
        
        byte[] writeData = {0x01, 0x00, 0x00, 0x00, 0x10, 0x00, 0x00, 
                           'T', 'e', 's', 't', ' ', 'D', 'a', 't', 'a', '!', 0x00, 0x00, 0x00, 0x00, 0x00};
        desfire.writeData(writeData);                               // WRITE_DATA
        
        desfire.getValue((byte) 0x02);                              // GET_VALUE
        desfire.credit((byte) 0x02, 100);                          // CREDIT
        desfire.debit((byte) 0x02, 50);                             // DEBIT
        desfire.limitedCredit((byte) 0x02, 25);                     // LIMITED_CREDIT
        
        byte[] recordData = {0x03, 0x00, 0x00, 0x00, 0x10, 0x00, 0x00,
                            'R', 'e', 'c', 'o', 'r', 'd', ' ', 'D', 'a', 't', 'a', '!', 0x00, 0x00, 0x00};
        desfire.writeRecord(recordData);                            // WRITE_RECORDS
        desfire.readRecords((byte) 0x03, 0, 1);                    // READ_RECORDS
        desfire.clearRecordFile((byte) 0x03);                      // CLEAR_RECORD_FILE
        
        desfire.commitTransaction();                                // COMMIT_TRANSACTION
        desfire.abortTransaction();                                 // ABORT_TRANSACTION
        
        System.out.println("\n=== All 35 commands demonstrated ===");
    }
}
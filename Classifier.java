import java.io.*;
import java.util.*;


// Johannes Thiessen 
// 05/30/2025
// CSE 123
// P3 Spam Classifier
// TA: Rushil Arun and Chris Ma 
// This class trains or loads a model that can be used to classify data. 
public class Classifier {

    private ClassifierNode overallRoot;
    
    // Behavior: This is a constructor that creates a classifier object
    // Exceptions: This method throws an IllegalArgumentException if the scanner passed in is 
    // null. This method throws an IllegalStateException if the model hasn't been created after 
    // processing the given scanner.
    // Parameters: sc(Scanner) - sc is a scanner that a client should pass in a file to, to be 
    // used to create a model based off the contents in the file. 
    public Classifier(Scanner sc) {

        if (sc == null) {
            throw new IllegalArgumentException();
        }

        scannerConstructor(sc);

        if (overallRoot == null) {
            throw new IllegalStateException();
        }
    }

    // Behavior: This is a method that the constructor above uses to help create a classifier
    // object and the model the classifier uses. 
    // Exceptions: none
    // Returns: none
    // Parameters: input(Scanner) - this is a scanner that is connected to a given file. In this
    // method it is passed into another helper method.
    public void scannerConstructor(Scanner input) {

        overallRoot = scannerConstructorHelper(input);
    }

    // Behavior: This method builds the model that this classifier object uses to classify data.
    // Exceptions: none
    // Returns: This method returns a ClassiferNode that serves as the starting point of the 
    // created model.
    // Parameters input(Scanner) - this is a scanner that is connected to a file that is used
    // to create the model that can be used to classify data. A client should pass in a file
    // they 
    private ClassifierNode scannerConstructorHelper(Scanner input) {
       
        if (input.hasNextLine()) {
             String line = input.nextLine();
            System.out.println(line);
            if (line.contains("Feature")) {
                String feature = line.substring("Feature: ".length());
                double threshold = 
                Double.parseDouble(input.nextLine().substring("Threshold: ".length()));
                ClassifierNode  decisionNode = new ClassifierNode(feature, threshold, null, null);
                System.out.println(decisionNode.feature);

                decisionNode.left = scannerConstructorHelper(input);
                decisionNode.right = scannerConstructorHelper(input);
            
                return decisionNode;
            } else  {
                String label = line;

                ClassifierNode labelNode = new ClassifierNode(label, null);
                System.out.println(labelNode.label);
                return labelNode;
            }
            
        }
        return null;

    }



    // Behavior: This is a constructor that creates a Classifier object.
    // Exceptions: This constructor throws an IllegalArgumentException if the TextBlock list 
    // and labels list are null, don't have the same size, or if they are empty.
    // Parameters: This constructor uses data(List<TextBlock) and labels(List<String>) these 
    // lists are used to create the model this classifier object uses to classify data.
    public Classifier(List<TextBlock> data, List<String> labels) {
        if (data == null || labels == null || data.size() != labels.size() || data.size() == 0 ||
            labels.size() == 0) {
            throw new IllegalArgumentException();
        }
       
        overallRoot = new ClassifierNode(labels.get(0), data.get(0));
        
        for (int i = 1; i < data.size(); i ++) {
            overallRoot = twoListConstructor(data, labels, i, overallRoot);
        }
        
    }

    // Behavior: This is a method that creates and trains a model based off of a list of 
    // TextBlocks and their corresponding String labels. This model can then be used to classify
    // data.
    // Exceptions: none
    // Returns: This method returns a Classifier node that serves as the starting point of the 
    // created model. 
    // Parameters: data(List<TextBlock>) - This is a list of TextBlocks, each TextBlock holds 
    // words and each words probability based off of the total words in a TextBlock. This
    // is used to build the model in conjunction with labels(List<String>). labels is a list
    // of strings where each label matches to a corresponding text block. index(int) this 
    // is used as the index in the data list and labels list. root(ClassifierNode) this is
    // the ClassifierNode that is used to create the model.
    private ClassifierNode twoListConstructor(List<TextBlock> data, List<String> labels,
                             int index, ClassifierNode root) {
        
        if (root.label == null) {
            if (root.threshold > data.get(index).get(root.feature)) {
                root.left = twoListConstructor(data, labels, index, root.left);
            } else {
                root.right = twoListConstructor(data, labels, index, root.right);
            }
            return root;
        } else {           
            if (!(labels.get(index).equals(root.label))) {
                
                String biggestDiff = root.data.findBiggestDifference(data.get(index));    
                
                double newThreshold = midpoint(data.get(index).get(biggestDiff), 
                                    root.data.get(biggestDiff)); 

                ClassifierNode decisionNode =  
                new ClassifierNode(biggestDiff, newThreshold, null, null);

                if (root.data.get(biggestDiff) >= newThreshold) {
                    decisionNode.left = new ClassifierNode(labels.get(index), data.get(index));
                    decisionNode.right =  root; 
                } else {
                    decisionNode.left = root; 
                    decisionNode.right = new ClassifierNode(labels.get(index), data.get(index));
                }
                
                return decisionNode;      
                
            }
            return root;
        }
    
    }





    // Behavior: This method takes a TextBlock and then returns a string of the corresponding 
    // label that goes along with the TextBlock. 
    // Exceptions: this method throws an IllegalArgumentException of the passed in TextBlock input
    // is null.
    // Returns: This method returns a String that is the label that goes with the passed in input.
    // Parameters: input(TextBlock) This is used to get the corresponding String label.
    public String classify(TextBlock input) {
        if (input == null) {
            throw new IllegalArgumentException();
        }
        return classify(overallRoot, input).label;      
    }

    // Behavior: This is a method that takes in a textBlock and ClassifierNode to find the String
    // label that goes with the passed in TextBlock input.
    // Exceptions: none
    // Returns: this method returns a ClassifierNode that is a leaf node that contains a label 
    // corresponding to the passed in textBlock input.
    // Parameters: curr(ClassifierNode) this is used to go through the model until a label node 
    // is reached. input(TextBlock) this is used to get the probability of a word in the 
    // input textBlock and then it is used to find the corresponding label.
    private ClassifierNode classify(ClassifierNode curr, TextBlock input) { // will need to use get(string word) method
        
        if (curr.label != null) {
            return curr;
        } 
        if(curr.threshold > input.get(curr.feature)) { 

            return classify(curr.left, input);
        } 
        return classify(curr.right, input);

    }

    // Behavior: This method saves a model to a file or prints it out to the console.
    // Exceptions: none
    // Returns: none
    // Parameters: output(PrintStream) this is file the client inputs to have the model saved to.
    public void save(PrintStream output) {
        save(output, overallRoot);
    }

    // Behavior: this method goes through a model and saves it to the clients passed in file.
    // Exceptions: this method throws an IllegalArgumentException if the passed in PrintStream
    // is null.
    // Returns: none.
    // Parameters: output(PrintStream) this is used to save the given model to a file 
    // root(ClassifierNode) this is used as the starting point to go through the model to 
    // save it to a file. 
    private void save(PrintStream output, ClassifierNode root) { // needs to be preOrder
        if (output == null) {
            throw new IllegalArgumentException("Output cannot be null");
        }
        if (root != null) {
            if (root.left != null || root.right != null) {

                output.println("Feature: " + root.feature);
                output.println("Threshold: " + root.threshold);
            } else {
                output.println(root.label);
            }
            save(output, root.left);
            save(output, root.right);
        }
    }

    // This is a class that represents a single node in the model.
    private static class ClassifierNode {

        public final TextBlock data;
        public final double threshold; 
        public ClassifierNode right;
        public ClassifierNode left;
        public final String feature; // for branch nodes
        public final String label ; // for leaf nodes

        // This constructor constructs a label node with the given data passed in
        // Parameters: label(String), data(TextBlock) these are data that the label node holds.
        public ClassifierNode(String label, TextBlock data) { // label node
            this.label = label;
            this.data = data;
            this.threshold = 0;
            this.feature = null;
            
        }

        // This constructs a decisionNode with the given data passed in.
        // Parameters: feature(String), threshold(double) these are the data stored in this node
        // right(ClassifierNode), left(ClassifierNode) these are references to link other 
        // ClassifierNodes
        public ClassifierNode(String feature, double threshold, 
                              ClassifierNode right, ClassifierNode left) { // decision node
            this.feature = feature;
            this.threshold = threshold;
            this.right = right;
            this.left = left;
            this.data = null;
            this.label = null;
        }

        

    }


    ////////////////////////////////////////////////////////////////////
    // PROVIDED METHODS - **DO NOT MODIFY ANYTHING BELOW THIS LINE!** //
    ////////////////////////////////////////////////////////////////////

    // Helper method to calcualte the midpoint of two provided doubles.
    private static double midpoint(double one, double two) {
        return Math.min(one, two) + (Math.abs(one - two) / 2.0);
    }    

    // Behavior: Calculates the accuracy of this model on provided Lists of 
    //           testing 'data' and corresponding 'labels'. The label for a 
    //           datapoint at an index within 'data' should be found at the 
    //           same index within 'labels'.
    // Exceptions: IllegalArgumentException if the number of datapoints doesn't match the number 
    //             of provided labels
    // Returns: a map storing the classification accuracy for each of the encountered labels when
    //          classifying
    // Parameters: data - the list of TextBlock objects to classify. Should be non-null.
    //             labels - the list of expected labels for each TextBlock object. 
    //             Should be non-null.
    public Map<String, Double> calculateAccuracy(List<TextBlock> data, List<String> labels) {
        // Check to make sure the lists have the same size (each datapoint has an expected label)
        if (data.size() != labels.size()) {
            throw new IllegalArgumentException(
                    String.format("Length of provided data [%d] doesn't match provided labels [%d]",
                                  data.size(), labels.size()));
        }
        
        // Create our total and correct maps for average calculation
        Map<String, Integer> labelToTotal = new HashMap<>();
        Map<String, Double> labelToCorrect = new HashMap<>();
        labelToTotal.put("Overall", 0);
        labelToCorrect.put("Overall", 0.0);
        
        for (int i = 0; i < data.size(); i++) {
            String result = classify(data.get(i));
            String label = labels.get(i);

            // Increment totals depending on resultant label
            labelToTotal.put(label, labelToTotal.getOrDefault(label, 0) + 1);
            labelToTotal.put("Overall", labelToTotal.get("Overall") + 1);
            if (result.equals(label)) {
                labelToCorrect.put(result, labelToCorrect.getOrDefault(result, 0.0) + 1);
                labelToCorrect.put("Overall", labelToCorrect.get("Overall") + 1);
            }
        }

        // Turn totals into accuracy percentage
        for (String label : labelToCorrect.keySet()) {
            labelToCorrect.put(label, labelToCorrect.get(label) / labelToTotal.get(label));
        }
        return labelToCorrect;
    }
}

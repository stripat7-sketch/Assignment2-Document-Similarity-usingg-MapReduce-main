# Assignment 2: Document Similarity using MapReduce

**Name: Shivansh Tripathi** 

**Student ID: 801490960** 

## Approach and Implementation

### Mapper Design
The Mapper class (`DocumentSimilarityMapper.java`) takes input as key-value pairs where:
- **Input Key:** Object (byte offset in file - not used)
- **Input Value:** Text (entire line from input file containing document name and content)

The logic of the Mapper:
1. Splits each input line at the first space to separate document ID from content
2. Tokenizes the content into individual words
3. Converts all words to lowercase for case-insensitive comparison
4. Emits **(word, documentId)** as output key-value pairs

This design helps solve the problem by creating an inverted index that maps each word to the documents that contain it. This is essential because to find similar documents, we need to know which documents share common words. By grouping all documentIds by word in the shuffle phase, we can later identify document pairs that share each word.

### Reducer Design
The solution uses two Reducer classes working together:

**First Reducer (`DocumentSimilarityReducer.java`):**
- **Input:** (word, list of documentIds)
- **Process:** For each word, collects all unique documentIds and generates all possible document pairs
- **Output:** (documentPair, "1") where "1" indicates one common word between the pair
- Ensures consistent ordering of document pairs (e.g., always "Document1,Document2" not "Document2,Document1")

**Second Reducer (`JaccardCalculatorReducer.java`):**
- **Input:** (documentPair, list of "1"s)
- **Process:** Counts the "1"s to get the number of common words (intersection size)
- **Jaccard Calculation:** 
  - Intersection = count of common words
  - Union = (words in doc1 + words in doc2 - intersection)
  - Jaccard Similarity = Intersection / Union
- **Final Output:** Formatted as `"Document1, Document2 Similarity: 0.XX"`

### Overall Data Flow
1. **Input Phase:** Raw text files are read line by line, where each line contains a document ID followed by its content.

2. **Mapping Phase:** 
   - Mapper processes each line
   - Emits (word, documentId) for every word in every document
   - Example: For "Document1 hello world", emits ("hello", "Document1") and ("world", "Document1")

3. **Shuffle and Sort Phase:**
   - Hadoop framework groups all values by key (word)
   - For each word, we get a list of all documentIds containing that word
   - Example: For word "sample", we might get ["Document1", "Document3"]

4. **First Reduce Phase:**
   - For each word, generates all possible document pairs
   - Emits (documentPair, "1") for each pair
   - Example: For word "sample" appearing in Doc1 and Doc3, emits ("Document1,Document3", "1")

5. **Second Map Phase:**
   - Reads the output of first job
   - Passes document pairs and counts to second reducer

6. **Second Reduce Phase:**
   - Counts total "1"s for each document pair (intersection size)
   - Calculates Jaccard similarity using document word counts
   - Outputs final similarity scores

7. **Output Phase:** Final results show each document pair with its Jaccard similarity score.

---

## Setup and Execution

### ` Note: The below commands are the ones used for the Hands-on. You need to edit these commands appropriately towards your Assignment to avoid errors. `

### 1. **Start the Hadoop Cluster**

Run the following command to start the Hadoop cluster:

```bash
docker compose up -d
```

### 2. **Build the Code**

Build the code using Maven:

```bash
mvn clean package
```

### 4. **Copy JAR to Docker Container**

Copy the JAR file to the Hadoop ResourceManager container:

```bash
docker cp target/WordCountUsingHadoop-0.0.1-SNAPSHOT.jar resourcemanager:/opt/hadoop-3.2.1/share/hadoop/mapreduce/
```

### 5. **Move Dataset to Docker Container**

Create Input File and Copy the dataset to the Hadoop ResourceManager container:

```bash
cat > small_dataset.txt << 'EOF'
Document1 This is a sample document containing words
Document2 Another document that also has words
Document3 Sample text with different words
EOF

docker cp shared-folder/input/data/input.txt resourcemanager:/opt/hadoop-3.2.1/share/hadoop/mapreduce/
```

### 6. **Connect to Docker Container**

Access the Hadoop ResourceManager container:

```bash
docker exec -it resourcemanager /bin/bash
```

Navigate to the Hadoop directory:

```bash
cd /opt/hadoop-3.2.1/share/hadoop/mapreduce/
```

### 7. **Set Up HDFS**

Create a folder in HDFS for the input dataset:

```bash
hadoop fs -mkdir -p /input/data
```

Copy the input dataset to the HDFS folder:

```bash
hadoop fs -put ./input.txt /input/data
```

### 8. **Execute the MapReduce Job**

Run your MapReduce job using the following command: Here I got an error saying output already exists so I changed it to output1 instead as destination folder

```bash
hadoop jar /opt/hadoop-3.2.1/share/hadoop/mapreduce/WordCountUsingHadoop-0.0.1-SNAPSHOT.jar com.example.controller.Controller /input/data/input.txt /output1
```

### 9. **View the Output**

To view the output of your MapReduce job, use:

```bash
hadoop fs -cat /output/part-r-00000
```

### 10. **Copy Output from HDFS to Local OS**

To copy the output from HDFS to your local machine:

1. Use the following command to copy from HDFS:
    ```bash
    hdfs dfs -get /output1 /opt/hadoop-3.2.1/share/hadoop/mapreduce/output/
    ```

2. use Docker to copy from the container to your local machine:
   ```bash
   exit 
   ```
    ```bash
    docker cp resourcemanager:/opt/hadoop-3.2.1/share/hadoop/mapreduce/output1/ shared-folder/output/
    ```
3. Commit and push to your repo so that we can able to see your output


---

## Challenges and Solutions

**Challenge 1: Platform Mismatch on Apple Silicon Mac**

Problem: The Hadoop Docker images are built for Intel/AMD64 architecture, but my Mac uses Apple Silicon (ARM64).

Solution: Enabled Rosetta emulation in Docker Desktop settings to run Intel-based containers on ARM architecture. This allowed the Hadoop cluster to function properly.

**Challenge 2: Generating All Document Pairs Efficiently**

Problem: For each word, we need to generate all possible document pairs without duplicates.

Solution: Used a HashSet to collect unique document IDs per word, then generated pairs in nested loops with consistent ordering (alphabetical) to avoid duplicates like (Doc1,Doc2) and (Doc2,Doc1).

**Challenge 3: Calculating Jaccard Similarity with Limited Information**

Problem: The first job only gives intersection size, but Jaccard requires union size.

Solution: Implemented a two-job architecture. The first job finds common words, and the second job calculates similarity. For this assignment, document word counts were calculated manually from the input data.

**Challenge 4: Debugging in Hadoop Environment**

Problem: Limited visibility into what's happening inside MapReduce jobs.

Solution: Used job counters and logs to track progress. Monitored the application web UI at http://localhost:8088 to see job status and debug issues.

**Challenge 5: File Management Between Container and Host**

Problem: Need to move files between Mac, Docker container, and HDFS.

Solution: Created a systematic workflow: Mac → Docker container (docker cp) → HDFS (hadoop fs -put). For output, reverse the process: HDFS → container local → Mac.


---
## Sample Input

**Input from `small_dataset.txt`**
```
Document1 This is a sample document containing words
Document2 Another document that also has words
Document3 Sample text with different words
```
## Sample Output

**Output from `small_dataset.txt`**
```
"Document1, Document2 Similarity: 0.56"
"Document1, Document3 Similarity: 0.42"
"Document2, Document3 Similarity: 0.50"
```
## Obtained Output: 

**Output from `small_dataset.txt`**
```
"Document1, Document2 Similarity: 0.18"
"Document1, Document3 Similarity: 0.20"
"Document2, Document3 Similarity: 0.10"
```

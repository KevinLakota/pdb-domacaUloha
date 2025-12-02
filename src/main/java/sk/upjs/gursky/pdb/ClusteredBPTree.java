package sk.upjs.gursky.pdb;

import sk.upjs.gursky.bplustree.BPTree;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClusteredBPTree extends BPTree<PersonStringKey, PersonEntry> {

    public static final int PAGE_SIZE = 4096;

    public ClusteredBPTree(File indexFile) throws FileNotFoundException, IOException, ClassNotFoundException {
        super(PersonEntry.class, indexFile);
    }

    public static ClusteredBPTree newTreeBulkLoading(File indexFile) throws IOException, ClassNotFoundException {
//        var tree = new ClusteredBPTree(indexFile);
//        tree.openNewFile();
        File dataFile = new File("person.tab");
        RandomAccessFile raf = new RandomAccessFile(dataFile, "r");
        FileChannel channel = raf.getChannel();
        ByteBuffer buffer = ByteBuffer.allocateDirect(PAGE_SIZE);

        List<PersonEntry> values = new ArrayList<>();

        for (int offset = 0; offset < raf.length(); offset += PAGE_SIZE) {
            buffer.clear(); // previniem pasku a zmazem ju
            channel.position(offset); // presuniem sa na disku na zaciatok stranky
            channel.read(buffer); // nacitam stranku do buffra
            buffer.rewind(); // previniem pasku/buffer na zaciatok
            int personCount = buffer.getInt();
            for (int i = 0; i < personCount; i++) {
                PersonEntry entry = new PersonEntry();
                entry.load(buffer);
                values.add(entry);
//                tree.add(entry);
            }
        }
        Collections.sort(values);
        var tree = new ClusteredBPTree(indexFile);
        tree.openAndBatchUpdate(values.iterator(), values.size());
        return tree;
    }

    public static ClusteredBPTree newTree(File indexFile) throws IOException, ClassNotFoundException {
        var tree = new ClusteredBPTree(indexFile);
        tree.openNewFile();
        File dataFile = new File("person.tab");
        RandomAccessFile raf = new RandomAccessFile(dataFile, "r");
        FileChannel channel = raf.getChannel();
        ByteBuffer buffer = ByteBuffer.allocateDirect(PAGE_SIZE);
        for (int offset = 0; offset < raf.length(); offset += PAGE_SIZE) {
            buffer.clear(); // previniem pasku a zmazem ju
            channel.position(offset); // presuniem sa na disku na zaciatok stranky
            channel.read(buffer); // nacitam stranku do buffra
            buffer.rewind(); // previniem pasku/buffer na zaciatok
            int personCount = buffer.getInt();
            for (int i = 0; i < personCount; i++) {
                PersonEntry entry = new PersonEntry();
                entry.load(buffer);
                tree.add(entry);
            }
        }
        return tree;
    }
}

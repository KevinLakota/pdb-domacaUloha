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

public class UnclusteredBPTree extends BPTree<PersonStringKey, SurnameAndOffsetEntry> {
    public static final int PAGE_SIZE = 4096;

    public UnclusteredBPTree(File indexFile) {
        super(SurnameAndOffsetEntry.class, indexFile);
    }

    public static UnclusteredBPTree newTreeBulkLoading(File indexFile) throws IOException, ClassNotFoundException {
//        var tree = new ClusteredBPTree(indexFile);
//        tree.openNewFile();
        File dataFile = new File("person.tab");
        RandomAccessFile raf = new RandomAccessFile(dataFile, "r");
        FileChannel channel = raf.getChannel();
        ByteBuffer buffer = ByteBuffer.allocateDirect(PAGE_SIZE);

        List<SurnameAndOffsetEntry> values = new ArrayList<>();

        for (int offset = 0; offset < raf.length(); offset += PAGE_SIZE) {
            buffer.clear(); // previniem pasku a zmazem ju
            channel.position(offset); // presuniem sa na disku na zaciatok stranky
            channel.read(buffer); // nacitam stranku do buffra
            buffer.rewind(); // previniem pasku/buffer na zaciatok
            int personCount = buffer.getInt();
            for (int i = 0; i < personCount; i++) {
                PersonEntry entry = new PersonEntry();
                entry.load(buffer);
                long entryOffset = offset + 4 + i * entry.getSize();
                values.add(new SurnameAndOffsetEntry(entry.surname,  entryOffset));
            }
        }
        Collections.sort(values);
        var tree = new UnclusteredBPTree(indexFile);
        tree.openAndBatchUpdate(values.iterator(), values.size());
        return tree;
    }

    List<PersonEntry> unclusteredIntervalQuery(PersonStringKey lower, PersonStringKey upper) {
        List<SurnameAndOffsetEntry> surnameAndOffsetEntries = this.intervalQuery(lower, upper);
        List<PersonEntry> result = new ArrayList<>();
        try {
            File dataFile = new File("person.tab");
            RandomAccessFile raf = new RandomAccessFile(dataFile, "r");
            FileChannel channel = raf.getChannel();
            ByteBuffer buffer = ByteBuffer.allocateDirect(PAGE_SIZE);
            for (SurnameAndOffsetEntry surnameAndOffsetEntry : surnameAndOffsetEntries) {
                int localOffset = (int) surnameAndOffsetEntry.offset % PAGE_SIZE;
                long pageOffset = surnameAndOffsetEntry.offset - localOffset;
                buffer.clear();
                channel.position(pageOffset);
                channel.read(buffer);
                buffer.position(localOffset);
                PersonEntry entry = new PersonEntry();
                entry.load(buffer);
                result.add(entry);
            }
            raf.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }
}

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

public class UnclusteredBPTreeSalary extends BPTree<SalaryKey, SalaryOffsetEntry> {

    public static final int PAGE_SIZE = 4096;

    public UnclusteredBPTreeSalary(File indexFile) {super(SalaryOffsetEntry.class, indexFile); }

    public static UnclusteredBPTreeSalary newTreeBulkLoading(File indexFile)
            throws IOException, ClassNotFoundException {

        File dataFile = new File("person.tab");
        RandomAccessFile raf = new RandomAccessFile(dataFile, "r");
        FileChannel channel = raf.getChannel();
        ByteBuffer buffer = ByteBuffer.allocateDirect(PAGE_SIZE);

        List<SalaryOffsetEntry> values = new ArrayList<>();

        for (int offset = 0; offset < raf.length(); offset += PAGE_SIZE) {
            buffer.clear();
            channel.position(offset);
            channel.read(buffer);
            buffer.rewind();

            int personCount = buffer.getInt();
            for (int i = 0; i < personCount; i++) {
                PersonEntry entry = new PersonEntry();
                entry.load(buffer);

                long entryOffset = offset + 4L + i * entry.getSize();
                values.add(new SalaryOffsetEntry(entry.salary, entryOffset));
            }
        }

        Collections.sort(values);

        var tree = new UnclusteredBPTreeSalary(indexFile);
        tree.openAndBatchUpdate(values.iterator(), values.size());

        raf.close();
        return tree;
    }

    List<PersonEntry> unclusteredIntervalQuery(SalaryKey lower, SalaryKey upper) {
        List<SalaryOffsetEntry> salaryEntries = this.intervalQuery(lower, upper);
        List<PersonEntry> result = new ArrayList<>();

        try {
            File dataFile = new File("person.tab");
            RandomAccessFile raf = new RandomAccessFile(dataFile, "r");
            FileChannel channel = raf.getChannel();
            ByteBuffer buffer = ByteBuffer.allocateDirect(PAGE_SIZE);

            for (SalaryOffsetEntry salaryEntry : salaryEntries) {
                int localOffset = (int) (salaryEntry.offset % PAGE_SIZE);
                long pageOffset = salaryEntry.offset - localOffset;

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

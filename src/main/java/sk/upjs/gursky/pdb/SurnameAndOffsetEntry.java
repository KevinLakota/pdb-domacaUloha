package sk.upjs.gursky.pdb;

import sk.upjs.gursky.bplustree.BPObject;

import java.nio.ByteBuffer;

public class SurnameAndOffsetEntry implements BPObject<PersonStringKey, SurnameAndOffsetEntry> {
    String surname;
    long offset;

    public SurnameAndOffsetEntry() {}

    public SurnameAndOffsetEntry(String surname, long offset) {
        this.surname = surname;
        this.offset = offset;
    }

    @Override
    public void load(ByteBuffer bb) {
        char[] data = new char[10];

        for (int i = 0; i < 10; i++) {
            data[i] = bb.getChar();
        }
        surname = new String(data);
        offset = bb.getLong();
    }

    @Override
    public void save(ByteBuffer bb) {
        for (int k = 0; k < 10; k++) {
            bb.putChar(surname.charAt(k));
        }
        bb.putLong(offset);
    }

    @Override
    public int getSize() {
        return 28;
    }

    @Override
    public PersonStringKey getKey() {
        return new PersonStringKey(surname);
    }

    @Override
    public int compareTo(SurnameAndOffsetEntry o) {
        return this.surname.compareTo(o.surname);
    }

    @Override
    public String toString() {
        return "[surname=" + surname + ", offset=" + offset + "]";
    }
}

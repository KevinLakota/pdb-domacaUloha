package sk.upjs.gursky.pdb;

import java.nio.ByteBuffer;

import sk.upjs.gursky.bplustree.BPKey;

public class SalaryKey implements BPKey<SalaryKey> {

    private static final long serialVersionUID = 1L;

    int value;

    public SalaryKey() {
    }

    public SalaryKey(int value) {
        this.value = value;
    }

    @Override
    public int getSize() {
        return Integer.BYTES; // 4
    }

    @Override
    public void load(ByteBuffer bb) {
        value = bb.getInt();
    }

    @Override
    public void save(ByteBuffer bb) {
        bb.putInt(value);
    }

    @Override
    public int compareTo(SalaryKey o) {
        return Integer.compare(this.value, o.value);
    }

    @Override
    public String toString() {
        return "SalaryKey{" + value + "}";
    }
}
package sk.upjs.gursky.pdb;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class ClusteredBPTreeTest {

	private static final File INDEX_FILE = new File("person.kl");
	private ClusteredBPTree bptree;
	
	@Before
	public void setUp() throws Exception {
//		bptree = ClusteredBPTree.newTree(INDEX_FILE);
        bptree = ClusteredBPTree.newTreeBulkLoading(INDEX_FILE);
	}

	@After
	public void tearDown() throws Exception {
		bptree.close();
        INDEX_FILE.delete();
	}

	@Test
	public void test() throws Exception {	
		long time = System.currentTimeMillis();
        List<PersonEntry> result = bptree.intervalQuery(new PersonStringKey("b"), new PersonStringKey("c"));
		time = System.currentTimeMillis() - time;

        System.out.println(result);
		System.out.println("search time: " + time + "ms, result size: " + result.size());

		assertTrue(result.size() > 0);
//		fail("required method 'intervalQuery' not implemented");
	}

    @Test public void testFirstEntries() {
        int count = 100;
        for (PersonEntry entry: bptree) {
            System.out.print(entry);
            if (--count == 0) break;
        }
    }
}

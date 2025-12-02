package sk.upjs.gursky.pdb;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class UnclusteredBPTreeTest {

	private static final File INDEX_FILE = new File("person.unkl");
	//private UnclusteredBPTree bptree;
    private UnclusteredBPTreeSalary bptreesalary;
	
	@Before
	public void setUp() throws Exception {
		//bptree = UnclusteredBPTree.newTreeBulkLoading(INDEX_FILE);
        bptreesalary = UnclusteredBPTreeSalary.newTreeBulkLoading(INDEX_FILE);
	}

	@After
	public void tearDown() throws Exception {
		//bptree.close();
        bptreesalary.close();
        INDEX_FILE.delete();
	}

	@Test
	public void test() throws Exception {	
		long time = System.currentTimeMillis();
		//List<PersonEntry> result = bptree.unclusteredIntervalQuery(new PersonStringKey("b"), new PersonStringKey("c"));
        List<PersonEntry> result = bptreesalary.unclusteredIntervalQuery(new SalaryKey(600), new SalaryKey(700));
		time = System.currentTimeMillis() - time;

        System.out.println(result);
        System.out.println("search time: " + time + "ms, result size: " + result.size());

        assertTrue(result.size() > 0);
//		fail("required method 'intervalQuery' not implemented");
	}

//    @Test public void testFirstEntries() {
//        int count = 100;
//        for (SurnameAndOffsetEntry entry: bptree) {
//            System.out.println(entry);
//            if (--count == 0) break;
//        }
//    }
    @Test public void testFirstEntries() {
        int count = 100;
        for (SalaryOffsetEntry entry: bptreesalary) {
            System.out.println(entry);
            if (--count == 0) break;
        }
    }
}

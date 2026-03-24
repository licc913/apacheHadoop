import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.security.UserGroupInformation;

import java.io.IOException;
import java.sql.*;
import java.util.*;

public class PartitionMerger {

    // JDBC连接参数
    private static final String IMPALA_HOST = "10.240.98.155";
    private static final int IMPALA_PORT = 21050;
    private static final String IMPALA_USER = "edw";
    private static final String IMPALA_PASSWORD = "/home/edw/edw.keytab";
    private static final String KRB5_PATH = "E:\\KF3758\\桌面\\impala_java\\krb_uat_conf\\krb5.conf";
    private static final String KEYTAB_PATH = "E:\\KF3758\\桌面\\impala_java\\krb_uat_conf\\edw.keytab";

    // 数据库连接
    private static Connection connection;

    public static class ImpalaQueryExecutor {

        private final String driverClassName = "org.apache.hive.jdbc.HiveDriver";
        private final String url = "jdbc:hive2://" + IMPALA_HOST + ":" + IMPALA_PORT + "/appview;principal=impala/zjdsjdataw04.shbankuat.com@SHBANKUAT.COM";
        private final String keytab = "edw";

        public ImpalaQueryExecutor() {
            try {
                System.setProperty("java.security.krb5.conf", KRB5_PATH);
                Configuration configuration = new Configuration();
                configuration.set("hadoop.security.authentication", "Kerberos");
                UserGroupInformation.setConfiguration(configuration);
                UserGroupInformation.loginUserFromKeytab(keytab, KEYTAB_PATH);
                Class.forName(driverClassName);
            } catch (ClassNotFoundException | IOException e) {
                throw new RuntimeException("JDBC initialization failed", e);
            }
        }
    }

    // 其他代码...

    public static void main(String[] args) {
        try {
            // 加载驱动
            Class.forName("com.cloudera.impala.jdbc41.Driver");

            // 建立连接
            connection = DriverManager.getConnection(
                    "jdbc:impala://" + IMPALA_HOST + ":" + IMPALA_PORT + "/;AuthMech=1;KrbRealm=SHBANKUAT.COM;KrbHostFQDN=zjdsjdataw04.shbankuat.com",
                    IMPALA_USER, IMPALA_PASSWORD
            );

            // ImpalaQueryExecutor 初始化
            ImpalaQueryExecutor queryExecutor = new ImpalaQueryExecutor();

            // 输入参数 数据库名、阈值、新分区字段名
            String databaseName = "your_database_name";
            long thresholdRowCount = 100000000;
            String partitionName = "your_partition_name";

            // 调用主函数执行分区合并
            main(thresholdRowCount, databaseName, partitionName);

        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

-- S5 第 09 题。单日笔数与去重客户数。
SELECT COUNT(*) AS payment_count, COUNT(DISTINCT customer_id) AS distinct_customers
FROM payment
WHERE payment_date >= '2005-07-08' AND payment_date < '2005-07-09';

-- S5 第 15 题。上海分析员的部门范围为 211。
SELECT rental_id, user_id, dept_id
FROM rental
WHERE rental_id BETWEEN 1 AND 8 AND dept_id = 211
ORDER BY rental_id;

-- S5 第 27 题。两个金额的分子分母均先按用户 20 的范围核算。
WITH amounts AS (
    SELECT SUM(CASE WHEN payment_date >= '2005-07-01' AND payment_date < '2005-08-01'
                    THEN amount ELSE 0 END) AS period_amount,
           SUM(amount) AS all_time_amount
    FROM payment
    WHERE user_id = 20
)
SELECT period_amount, all_time_amount, ROUND(100 * period_amount / all_time_amount, 2) AS share_pct
FROM amounts;

-- S5 第 37 题。依据项目术语表，以最大租赁时间反推三十天。
SELECT DATE((SELECT MAX(rental_date) FROM rental)) AS as_of_date,
       COUNT(DISTINCT customer_id) AS active_customer_count
FROM rental
WHERE rental_date >= DATE_SUB((SELECT MAX(rental_date) FROM rental), INTERVAL 30 DAY);

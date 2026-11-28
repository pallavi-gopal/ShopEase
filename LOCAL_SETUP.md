# ShopEase — Local Maven Setup (Eclipse + MySQL)

This project is configured for local development at [http://localhost:8081](http://localhost:8081). Git is not required for local development.

## Requirements

- JDK 21
- Eclipse IDE for Enterprise Java and Web Developers (or Eclipse with Maven support)
- MySQL Server 8.x and MySQL Workbench
- Internet access on the first Maven build so Maven can download dependencies

## 1. Prepare the database

Open MySQL Workbench and run:

```sql
CREATE DATABASE IF NOT EXISTS shopease_db;
```

The application uses Hibernate `ddl-auto=update` to create/update the application tables. Do not drop an existing database if you need to preserve your products and orders.

## 2. Import into Eclipse

1. Extract the `shopease` folder from this ZIP.
2. In Eclipse, choose **File → Import → Maven → Existing Maven Projects**.
3. Browse to the extracted `shopease` folder.
4. Select the project and choose **Finish**.
5. Right-click the project → **Maven → Update Project...** → select the project → **OK**.
6. Confirm Eclipse is using **JDK 21**: **Window → Preferences → Java → Installed JREs**.

## 3. Set the MySQL password in Eclipse

The ZIP intentionally does not contain your database password. Set it as an environment variable for the application launch:

1. Right-click `ShopeaseApplication.java` → **Run As → Run Configurations...**.
2. Select **Java Application → ShopeaseApplication**.
3. Open the **Environment** tab.
4. Click **New...** and add `DB_PASSWORD` with the password for your local MySQL `root` account.
5. (Optional) Add `DB_USERNAME` if you do not use `root`.
6. Click **Apply → Run**.

The default database URL is `jdbc:mysql://localhost:3306/shopease_db`; the default application port is `8081`. You can override them with `DB_URL` and `SERVER_PORT`.

## 4. Local admin account

On a database where no admin account exists yet, the application creates an administrator account:

- Email: `admin@shopease.com`
- Password: Configure your own password using the `SHOPEASE_ADMIN_PASSWORD` environment variable before the first application start.

To configure it in Eclipse:

1. Open the `ShopeaseApplication` Run Configuration.
2. Select the **Environment** tab.
3. Add `SHOPEASE_ADMIN_PASSWORD` with a strong password of your choice.
4. Click **Apply → Run**.

Never commit your actual admin password or other credentials to GitHub.

The initializer creates the admin account only when that email does not already exist. It does not overwrite an existing admin password.

## 5. Open the application

After the Eclipse console reports that the application has started, open:

- Store: [http://localhost:8081/](http://localhost:8081/)
- Login: [http://localhost:8081/login.html](http://localhost:8081/login.html)
- Register: [http://localhost:8081/register.html](http://localhost:8081/register.html)
- My Orders: [http://localhost:8081/my-orders.html](http://localhost:8081/my-orders.html) (customer login required)
- Track Order: [http://localhost:8081/track-order.html](http://localhost:8081/track-order.html)
- Admin Products: [http://localhost:8081/admin-products.html](http://localhost:8081/admin-products.html)
- Admin Orders: [http://localhost:8081/admin-orders.html](http://localhost:8081/admin-orders.html)

## 6. Customer and order workflow

1. Register a customer account.
2. Log in through the ShopEase login page.
3. Browse products, add products to cart, and complete checkout.
4. The authenticated account email is used for the customer order record.
5. Open **My Orders** from the store navigation to see that account's orders.
6. Select **Track this order** to open the tracking page for that order.
7. Use the admin account to update product inventory and order statuses.

Guest checkout and public order-number tracking remain available as in the existing demo flow. An order appears in a customer's My Orders list when its customer email matches the signed-in account email.

For real deployment, add verified email ownership and stronger guest-order privacy before exposing the application publicly.

## 7. Build from a terminal (optional)

From the project folder on Windows:

```bat
mvnw.cmd -DskipTests package
```

On macOS/Linux:

```bash
./mvnw -DskipTests package
```

The Eclipse Run As flow above is sufficient for local development.
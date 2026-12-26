# Cloud: Azure, AWS and Google Cloud

> The same things under three names, how to put an application together, and what to do when the bill or a region explodes. If you know Azure, this shows you what to say at Amazon and Google.

**Contents**

- [1. The names](#1-the-names)
- [2. How the parts fit together](#2-how-the-parts-fit-together)
- [3. Where should it run?](#3-where-should-it-run)
- [4. Storing things](#4-storing-things)
- [5. Staying up](#5-staying-up)
- [6. Security](#6-security)
- [7. Money](#7-money)
- [8. Everything as code](#8-everything-as-code)
- [9. "What do you do when...?"](#9-what-do-you-do-when)
- [10. Questions they ask](#10-questions-they-ask)
- [11. Practise: 45 minutes](#11-practise-45-minutes)

## 1. The names

In an interview, say what the thing is first and then the product: "a queue, for example SQS". Then nobody has to know Azure.

| What it is | Azure | AWS | Google Cloud |
| --- | --- | --- | --- |
| Virtual machine | Virtual Machines | EC2 | Compute Engine |
| Kubernetes, managed | AKS | EKS | GKE |
| Containers without a cluster | Container Apps | ECS on Fargate | Cloud Run |
| Functions | Azure Functions | Lambda | Cloud Run functions |
| Object storage | Blob Storage | S3 | Cloud Storage |
| Disk | Managed Disks | EBS | Persistent Disk |
| Relational database | Azure SQL, PostgreSQL | RDS, Aurora | Cloud SQL, AlloyDB |
| Relational, over regions | Azure SQL failover groups, but they copy later | Aurora DSQL | Spanner |
| Key-value, documents | Cosmos DB | DynamoDB | Firestore, Bigtable |
| Cache | Azure Managed Redis | ElastiCache | Memorystore |
| Queue | Service Bus, Storage Queue | SQS | Pub/Sub |
| Tell many at once | Event Grid, Service Bus topics | SNS, EventBridge | Pub/Sub, Eventarc |
| Event log | Event Hubs | Kinesis, MSK | Pub/Sub, Managed Kafka |
| Load balancer, layer 7 and 4 | Application Gateway, Load Balancer | ALB, NLB | Cloud Load Balancing |
| CDN | Front Door | CloudFront | Cloud CDN |
| DNS | Azure DNS | Route 53 | Cloud DNS |
| Private network | Virtual Network | VPC | VPC |
| Who may do what | Entra ID, Azure RBAC | IAM | IAM |
| Identity for a service | Managed identity | IAM role | Service account |
| Secrets and keys | Key Vault | Secrets Manager, KMS | Secret Manager, Cloud KMS |
| Logs and metrics | Azure Monitor | CloudWatch | Cloud Observability |
| Data warehouse | Fabric | Redshift | BigQuery |
| Everything as code | Bicep | CloudFormation, CDK | Infrastructure Manager |

**Terraform** describes all three in one language, and most companies outside the cloud providers use it.

## 2. How the parts fit together

![Users reach the CDN and the load balancer. Behind it, app servers run in three zones inside a private network. They use a database with a copy in another zone, a cache, and object storage. Only the load balancer can be reached from the internet, and the storage through signed links.](images/cloud-how-the-parts-fit-together.png)

*The same drawing works in all three clouds. Only the names change.*

| Word | What it means |
| --- | --- |
| Region | A place, such as Mumbai. Regions rarely fail together, but shared parts such as sign-in, DNS or the CDN can stop all of them |
| Zone | One or more buildings in a region with their own power. Usually three |
| Public subnet | Can be reached from the internet. The load balancer belongs here, and in AWS also the NAT gateway |
| Private subnet | Cannot. Apps and databases belong here |
| NAT gateway | Lets private machines go out, for example for updates. It costs money for each gigabyte |
| Security group | A firewall around one machine or service: who may come in, on which port. Answers get out by themselves. In AWS, a *network ACL* guards the whole subnet, and you must allow the answers too |
| Private endpoint | A way to a cloud service that doesn't go over the internet |
| Peering, VPN | Two private networks joined directly. Or your office joined through an encrypted tunnel |

## 3. Where should it run?

| Way | Good for | You look after | Watch for |
| --- | --- | --- | --- |
| Virtual machine | Old software, special hardware | System, updates, scaling | It costs the same when nobody uses it |
| Kubernetes | Many services, own rules | The cluster and its add-ons | Needs people who know it |
| Containers without a cluster | Most web services | Only your image | Fewer settings |
| Functions | Events, rare or uneven load, glue | Only your code | Cold starts, time limits, connections to the database |

- **Cold start:** the first call after a break has to start everything, and so does each extra copy in a rush. Keep a few copies warm, make the package small, and open connections outside the handler.
- **Time limit:** in AWS it was 15 minutes for years, and since November 2026 it's 30. Google allows 60 for calls over HTTP. In Azure's newer plans you may set it as high as you like, but a call over HTTP must answer within about four minutes. For longer work, use a container job or cut the work into steps.
- **A thousand functions at once** open a thousand connections to the database. Put a pooler in between, or a queue in front.

> **Say this:** "I'd start with containers without a cluster. It scales by itself, and nobody has to look after servers. If we get many services with special needs, I'd move to Kubernetes. The image stays the same."

## 4. Storing things

| Kind | What it is | Good for | Not for |
| --- | --- | --- | --- |
| Object | Whole files under a name, over HTTP | Pictures, backups, logs, any size | Changing a few bytes |
| Block | A disk for one machine | Databases | Sharing |
| File | A network folder for many machines | Old software that needs a folder | High speed |

- **Classes by use:** often, rarely, archive. The rarer, the cheaper to keep, and the dearer to read. Let rules move old files by themselves.
- **Large files** go straight from the browser to the storage, with a signed address that runs out.
- Object storage shows a new file at once, to everybody. That was different years ago, and some old articles still say so.

## 5. Staying up

One machine fails often, a zone rarely, and a region almost never. How far you go depends on what an hour of standstill costs.

| Way | What stands ready in the second region | Back after (RTO) | You may lose (RPO) | Price |
| --- | --- | --- | --- | --- |
| Backup | Only copies of the data | Hours | Hours | Low |
| Pilot light | The database runs. The servers are off | Tens of minutes | Seconds to minutes | Medium |
| Warm standby | Everything, but small | Minutes | Seconds | High |
| Both at work | Everything, in full use | Seconds to a minute | Nearly nothing | Highest |

**Three zones are enough for most systems.** A second region only counts if you practise the switch: stop writing in the old region, make the copy the main one, then send the traffic over with DNS or a global load balancer. Going back is the same work again. And say what happens to data that wasn't copied yet.

**Two ideas that Amazon likes.** *Cells* are several small, complete copies of the system, each for a part of the customers, so that a fault hits only that part. *Static stability* means that you keep enough servers running to lose a zone without starting new ones, because starting new ones may not work on that day.

## 6. Security

- **No keys that live forever.** Services get an identity, and people sign in with a second factor.
- **As few rights as possible:** this service may read this bucket, and nothing else. No `*`.
- **Closed by default:** block public access for the whole account, and open single things on purpose.
- Encrypt everything, with keys in the key service. Log who did what (*CloudTrail*, *Activity log*), and keep these logs where an attacker can't delete them. Who **read** a file isn't logged by default, so switch that on for important buckets.
- Separate accounts for production and tests. A mistake then stays in its own room.
- **Shared responsibility:** the provider looks after the building and the machines. Your settings, your data and your rights are always yours.

## 7. Money

| What costs too much | What helps | Usual saving |
| --- | --- | --- |
| Servers that do nothing | Measure for two weeks, then take a smaller size | Often a third or more |
| Tests that run at night | Switch off from evening to morning, and on weekends | About two thirds |
| Steady load at the normal price | Commit for one or three years | A third to two thirds |
| Work that can be repeated | Spot machines, which can be taken away at any time | Up to 90% |
| Data that leaves the cloud | A CDN, compression, stay in one region | It depends |
| Traffic between zones | Talk to the copy in your own zone first | It depends |
| Logs that nobody reads | Shorter storage, only a part of the normal ones | Often half |

**Say a price in your design.** "We add 100 TB each month. In object storage, 100 TB cost roughly 2,300 dollars a month, so data should move to a cheaper class after 30 days." One such sentence shows that you've run something for real.

## 8. Everything as code

Nobody clicks a production system together. You write down what should exist, look at the changes, and let a tool do it:

```ini
resource "aws_s3_bucket" "invoices" {
  bucket = "shop-invoices-prod"
}

resource "aws_s3_bucket_public_access_block" "invoices" {
  bucket                  = aws_s3_bucket.invoices.id
  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}

resource "aws_s3_bucket_versioning" "invoices" {
  bucket = aws_s3_bucket.invoices.id
  versioning_configuration {
    status = "Enabled"
  }
}
```

| Command | What it does |
| --- | --- |
| `terraform init` | Loads what it needs |
| `terraform plan` | Shows what would change. **Read it, above all the lines with "destroy"** |
| `terraform apply` | Does it |
| `terraform state list` | What does it know about? |
| `terraform import` | Takes over something that was made by hand |

The **state** says which real thing belongs to which line. Keep it in shared storage with a lock, never in Git, because it can contain secrets. If someone changes something by hand, the next plan shows it (**drift**).

## 9. "What do you do when...?"

| It happens | Do this |
| --- | --- |
| The bill has doubled | Look at the costs by service and by day. When did it start? Usual finds: a test nobody switched off, logs at the finest level, a loop that calls a paid service, data between regions. Then set an alarm on the budget |
| A region is down | Is it really the region? Then switch over as practised, or say honestly that you wait. Don't invent a plan at that moment |
| "Access denied" | Who's asking, for what, and which rule says no? Often there are two: the rights of the role, and the policy of the thing itself |
| The app can't reach the database | Same network? Does the security group let the app in? Is the name right? Then test from the same subnet |
| "Too many requests" from the cloud itself | You've reached a limit of the account. Try again with growing waits, ask for less, and have the limit raised **before** a large event |
| A bucket was public | Close it. If reads were logged, see who read what. If not, assume that everything was read. Tell security. Then block it for the whole account |
| You must move a system into the cloud | First as it is, if you're in a hurry. Then change what costs most: the database to a managed one, then containers. Data first as a copy that follows, then switch |

## 10. Questions they ask

| They ask | Short answer |
| --- | --- |
| Region or zone? | Another place, or another building in the same place. Zones are so close that each write can be copied at once |
| Bigger machines or more machines? | Bigger is simple, but it ends somewhere. More only works without local state |
| When not serverless? | Steady high load, long jobs, or very low delay |
| Queue or notification? | One worker does the job. Or many are told |
| How does SQS work? | You take a message, and it's hidden from the others for a while (*visibility timeout*). Delete it when you're done, or it comes back. After a few tries it goes into the *dead-letter queue*. A FIFO queue keeps the order within each group |
| How do you choose the key in DynamoDB? | Many different values that are used evenly: the customer and not the date, or one partition gets hot. A second key sorts within it. Other questions need an index, which is always slightly behind. Normal reads may be slightly old too, unless you ask for a *consistent* one |
| Object storage or database? | Large files go into the storage, and their name, owner and size into the database |
| What is a role? | A bundle of rights. In AWS, a service or a person takes it on for a short time. In Azure and Google Cloud, you give it to someone |
| How do you keep secrets out of the image? | An identity, and the vault at the start |
| What do you scale on? | Queue length or requests for each server. The CPU often rises too late |
| One cloud or several? | One, and do it well. Several cost twice the knowledge. Exceptions: the law, or customers who demand it |
| How do you avoid being locked in? | Containers, PostgreSQL, Kafka. And accept it where it saves a year of work |
| What's the first thing you check in someone else's cloud? | Who has which rights, what's open to the internet, whether backups have been tested, and the bill |
| Blue-green with a database? | Both use the same one, so changes must fit both versions |

## 11. Practise: 45 minutes

1. Take one design from the HLD guide, and name every box in AWS words. Then in Google words.
2. Work out the price of storing one year of your data, with and without an archive after 30 days.
3. Explain to a manager in two minutes why a second region costs so much, and when it's worth it.
4. Which five things would you check first after joining a team with a cloud system you don't know?

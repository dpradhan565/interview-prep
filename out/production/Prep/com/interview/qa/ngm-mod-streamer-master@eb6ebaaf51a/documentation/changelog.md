# Version 3.6.0
Release date: TBD
## Items : 
- NET-27824: Fixes Route issue on multiple predicate on single destination
- NET-35206: Getting issue while using custom function in Enrichment

# Version 3.3.3
Release date: 10th September 2024
## Items:
- NET-11765: Fixes the CreateTime for the records produced by Route Stage

# Version 3.3.2
Release date: 09th September 2024
## Items:
- NET-26421: Aggregation with null eventTime causing streamer crashed

Release date: TBD
## Items:
- NET-26705: Deprecate plaintext credentials

# Version 3.3.0
Release date: 06th September 2024
## Items:
- NET-24067: Add UUID headers to partial topic

# Version 3.2.0
Release date: 27th Aug 2024
## Items:
- NET-18576: Repartition topics auto cleanup

# Version: 3.1.2
Release date: 27 Aug 2024
## Items:
- NET-24481: Streamer Ad-Hoc Query Interface Support HTTP/2 and TLS

# Version: 3.1.1
Release date: TBD
## Items:
- NET-24698:  Add headers to Metadata and SessionData classes

# Version: 3.1.0
Release date: 2d July 2024
## Items:
- NET-19764: Add configuration parameters to support Kerberos authentication

# Version: 3.0.2
Release date: 4th June 2024
## Items:
- NET-22606: Remove headers support from Aggregation stage selectKey config

# Version: 2.23.0
Release date: 4th June 2024
## Items:
- NET-3331(ODF-6079): Support headers in Aggregation Stage
- NET-3588: Documentation Reprocess stage headers support

# Version: 2.22.0
Release date: 29th May 2024
## Items:
- NET-3540: Deduplication stage headers support

# Version: 2.21.2
Release date: 21th May 2024
## Items:
- NET-19521: Streamer stucked after ref topic cleanup

# Version: 2.21.1
Release date: 21th May 2024
## Items:
- NET-411: Fix the issue with string comparison in predicates for deduplication stage

# Version: 2.21.0
Release date: 17th May 2024
## Items:
- NET-1688: Implement New configuration: "lateEventHandling" in Bill cycle Aggregation Stage

# Version: 2.20.0
Release date: 17th May 2024
## Items:
- ODF-6082: Add headers support for Resequencing stage

# Version: 2.19.3
Release date: 2 May 2024
## Items:
- ODF-7853: ClassCastException seen when purging records from rerating
 
# Version: 2.19.2
Release date: 26th April 2024
## Items:
- ODF-7691: Add support for onMapping hookpoint

# Version: 2.19.1
Release date: 23rd April 2024
## Items:
- ODF-7528: Update addTopicNameHeader config details

# Version: 2.19.0
Release date: 22nd April 2024
## Items:
- ODF-6083: Add headers support to Correlation stage.

# Version: 2.18.0
Release date: 18th April 2024
## Items:
- ODF-7546: Handle the scenarios related to uncaught exception handling.
- ODF-2727: Health check service for liveness probe. 

# Version: 2.17.0
Release date: 15th April 2024
## Items:
- ODF-7716: Support a flag in Mapping stage to include the original message in the output
 
# Version: 2.16.2
Release date: 10th April 2024
## Items:
- ODF-6080: Support headers in Enrichment Stage

# Version: 2.16.1
Release date: 27th March 2024
## Items:
- ODF-7583: Update documentation for new RefData loading

# Version: 2.16.0
Release date: 25th March 2024
## Items:
- ODF-7476: Allow input traffic only when RefData is loaded for useLocalState=false
- ODF-7477: Allow input traffic only when RefData is loaded for useLocalState=true

# Version: 2.15.0
Release date: 19th March 2024
## Items:
- ODF-6094: Support gb manipulation functions as built-in functions in ANDF

# Version: 2.14.14
Release date: 1st March 2024
## Items:
- ODF-6702: Add a UUID header to the aggregate record and the corresponding input records
- ODF-6173: Split Stage: Support hookpoint
- SM-20118: Sixhr summary streamer inconsistent flush issues
- ODF-7726: Support new configuration that uses eventime(message time) for determining the Session
- SM-20148: AT&T OneMediation:  Dynamic iterating for array not working when input schema and output schema structure is different

# Version: 2.14.13
Release date: 13th February 2024
## Items:
- SM-19533: Retry mechanism not working as expected after connectivity restored between BI360 pods and Kafka

# Version: 2.14.10
Release date: 1st February 2024
## Items:
- SM-19604: billCycle Aggregation is not publishing record in partialTopic after schema update

# Version: 2.14.6
Release date: 19th January 2024
## Items:
- ODF-6751: Time window Aggregation - Flush any records in the previous missed cycle during the start

# Version: 2.14.4
Release date: 17th January 2024
- SM-20039: Add log for Flushing strategy. 

# Version: 2.14.3
Release date: 9th January 2024
## Items:
- SM-19905: Issue in streamer with timeWindow Config: Records flushed at unexpected interval with few hours' gap
- SM-20025: Missing EOC File BFEVT post 2311 CGF Upgrade

# Version: 2.14.2
Release date: 9th January 2024
## Items:
- SM-19905: Issue in streamer with timeWindow Config: Records flushed at unexpected interval with few hours' gap
- SM-20025: Missing EOC File BFEVT post 2311 CGF Upgrade

# Version: 2.14.1-1 (23.12)
Release date: 12th January 2024
## Items:
- ODF-6830: Fixed in band bug for TimeWindow aggregation, that flushesh past window cycle immediately.  

# Version: 2.14.1
Release date: 9th January 2024
## Items:
- SM-19951: Error retrieving Avro schema - due to ConnectDefault in the schema

# Version: 2.14.0
Release date: 4th January 2024
## Items:
- ODF-6694: Support usage of Array/Map types in built-in and custom functions

# Version: 2.13.0
Release date: 18th December 2023
## Items:
- ODF-6687: R-13610: Enrichment Stage-Support "sql" type of queries

# Version: 2.12.22
Release date: 13th December 2023
## Items:
- ODF-7202: Streamer is not updating purgeValueChange for all records that contains purgePredicate value

# Version: 2.12.21
Release date: 11th December 2023
## Items:
- SM-19846: Issue in streamer: Records did not get flushed at reportAt

# Version: 2.12.20
Release date: 1st December 2023
## Items:
- ODF-6747: Enrichment Stage - Support built-in functions for enrichFields attribute

# Version: 2.12.19
Release date: 29th November 2023
## Items:
- ODF-6715: Deduplication Stage - Support built-in functions for lookupKeys attribute

# Version: 2.12.18
Release date: 28th November 2023
## Items:
- ODF-6714: Enrichment Stage - Support built-in functions for refTableKey attribute

# Version: 2.12.17
Release date: 20th November 2023
## Items:
- ODF-6716: Routing Stage - Support built-in functions for predicate attribute

# Version: 2.12.16
Release date: 9th November 2023
## Items:
- SM-19683: Issue in streamer: onPurge function called unexpectedly

# Version: 2.12.15
Release date: 7th November 2023
## Items:
- SM-19689: Fix for collision with lookup only enrichment

# Version: 2.12.14
Release date: 7th November 2023
## Items:
- SM-19685: Not a valid schema field: _line

# Version: 2.12.8
Release date: 25th October 2023
## Items:
- ODF-6022: Support lookup only in Enrichment Stage

# Version: 2.12.4
Release date: 18th October 2023
## Items:
- SM-19521: Error metric(_error) is creating multiple fields in Array

# Version: 2.12.0
Release date: 15th September 2023
## Items:
- ODF-5853: Support forward in all streamer stages
- ODF-5854: Support forward at predicate level(destination) in the routing stage

# Version: 2.11.3
Release date: 5th July 2023
## Items:
- ODF-6315: Streamer scriptMapKeyType: STRING not working

# Version: 2.11.1
Release date: 19th June 2023
## Items:
- SM-18684: Streamer start up with error when Validation Predicates uses Validation Rules with numbering more than 2 digits (more than 9), exmaple rule.10.

# Version: 2.11.0
Release date: 16th June 2023
## Items:
- ODF-5863: [Spike]Support for functions
- ODF-4940: Conditional Mapping - Support Mapping Predicate
- FVG-24638: Streamer JSON Serialization Support
- SM-18401: ODF 23.03 streamer crashed due to insufficient memory
- ODF-4909: Implement Target Formatter 'DateFormat'
- ODF-4942: Constant Value Mapping
- ODF-4938: Support Concatenation of Derived Fields
- ODF-4469: Mapping Stage-Support headers in source fields
- ODF-4467: Routing Stage-Support headers in the predicate and also in the hookpoints
- ODF-4462: Validation Stage-Support Headers in the rule fields
- ODF-5112: Slicing capability in the fields
- ODF-5109: Support Date based rules
- ODF-5113: Support for cross field Validations
- ODF-5114: Support a simple date function for use in rules
- ODF-5110: Support Mutually exclusive rules and predicates
- ODF-4464: Support Action for Validation Predicates
- ODF-6034: Update Mapping test cases to support new header configuration conventions
- ODF-5053: Enrichment Stage Record Categorization
- ODF-5057: Implement Statistics Aggregation Process - Audit Record(Ingestion/Distribution)

# Version: 2.10.4
Release date: 2nd May, 2023
## Items:
- ODF-5108: Support String based rules
- ODF-5109: Support Date based rules
- ODF-5863: Support for Functions

# Version: 2.10.2
Release date: 31st March, 2023
## Items:
- ODF-5596: TimeWindow flushPredicate and flushInactivity not working

# Version: 2.10.1
Release date: 22nd March, 2023
## Items:
- ODF-5313: Refactor Range Strategy to make it more performant

# Version: 2.10.0
Release date: 21st March, 2023
## Items:
- ODF-5303: Uplift ANDF 22.12 Streamer with SBA 22.12 Rolldown
- ODF-4452: Support regexp rule
- ODF-4454: Support startInclusive, endExclusive rules
- ODF-4457: Support allowedValues rule
- ODF-4453: Support minLength, maxLength, exactLength rules (Validation)
- ODF-4456: Support dateTimeFormat rule (Validation)
- ODF-4459: Support Default Validation logic (Validation)
- ODF-4455: Support required rule (Validation)
- ODF-5288: Support for nested fields (Validation)
- ODF-4463: Support Multiple Predicates (Validation)
- ODF-5315: Correlation Stage: Support selectKey Configuration
- ODF-5307: Correlation Stage: Support for Hookpoints
- ODF-3121: [Visibility of Flow State] Visibility of Flow State
- ODF-5281: Avro scriptMapKeyType STRING Conversion error in Streamer
- ODF-1404: Correlation Stage: support Inner Join and left join(excluding inner join)
- ODF-5316: Correlation Stage: Support Category
- ODF-5457: Update master with latest SBA libraries
- ODF-5201: Kafka streams uplift to 3.3.1
- ODF-5360: Regression fix for ODF-5201 kafka streams uplift
- ODF-5217: Support Repartitioning using subset of keys
- ODF-5202: Support Purge of Aggregate using subset of keys
- ODF-5253: Support flushing of Aggregate using subset of keys
- SM-17819: odf-streamer: Enrichment stage: deletion of ref data record does not take effect
- SM-17954: odf-streamer: Enrichment stage: starts consuming from inputTopics BEFORE ref data is fully loaded
- SM-17980: BillCycle Aggregation is flushing data before cycle_close_date
- SM-17642: TimeWindow Aggregation is not flushing data on time with gracePeriod and cronSchedules configuration
- SM-17660: timeWindow aggregation is not flushing data after timeWindow elapses
- SM-18091: [OMDS] ANDF Streamer - Issue in Loading Large Number of Reference Data
- ODF-5313: Refactor Range Strategy to make it more performant

# Version: 2.9.1
Release date: 16th December, 2022
## Items:
- ODF-5220: Fix duplicate customProperties file being mounted

# version 2.9.0
Release date: 13th December, 2022
## Items:
- ODF-4458: Support for hookpoint
- ODF-4460: Support for Actions
- ODF-3686: Support for multi-strategy lookup

# Version: 2.8.2
Release date: 8th December, 2022
## Items:
- ODF-4741: [Minikube] Fix Jenkins failure
- ODF-4723: Streamer Loads Re-loads Custom Properties Without Restarting
- ODF-4417: Custom Properties Can be Configured Inline in values.yaml
- ODF-5134: [ANDF CVE] odf-streamer:2.9.0


# Version: 2.8.1
Release date: 22nd November, 2022
## Items:
- ODF-2832: [Sonarqube] Static code analysis fixes for Streamer
- ODF-4340: [SM-16746-PR] Unable to specify list of schemaregistry URLs in streamer config
- ODF-4731: Streamer Hook Points Support customProperties [C]
- ODF-4319: Enrichment Module Hook Point Support Kafka Header Enrichment
- SM-17411: Getting 'User is denied operation Write on Subject: com.att.cgf.iebus.ist02.usage-report-value; error code: 40301' for the image 2.6.13
- REQUEST-12071: Re-sequencing - Support Flushing of State Store on Request
- ODF-4470: Support alias name for all stages
- ODF-4381: Streamer Hook Points Support customProperties [A]
- ODF-3938: Refactor AvroWalker to eliminate NPE
- ODF-4418: Streamer Hook Points Support customProperties [B]
- ODF-3685: Support for new "key and range" lookup strategy
- ODF-4383: Sample Hook Point Implementation Demonstrating Use of Custom Properties

# Version: 2.8.0
Release date: 28th September, 2022
## Items:
- ODF-5134: [ANDF-CVE] odf-streamer:2.9.0
- ODF-3685: Support for new "key and range" lookup strategy
- ODF-3824: CVEs on Jackson libs
- ODF-3218: Ability to Configure Multiple Stages of the Same Type in a Streamer 
- ODF-3919: [Aggregation] Module Enhancements 
- ODF-4034: [Metadata - Streamer-Backward Compatibility] Metadata Supporting Operational Lineage
- ODF-3150: SBA uptick
- ODF-3005: [Mapping] Module Enhancements 
- ODF-3933: Event Time Type not supported in Bill Cycle Aggregation
- ODF-4099: Streamer defaultValueSerde Serdes$DoubleSerde not supported
- ODF-4335: Streamer Enrichment not updating local state from previously filled ref topic
- ODF-4376: Enchriment test suite is producing messages to ref-topic on randomly order
- ODF-4142: [ODF CVEs] Fix CVEs in odf-streamer:2.7.3 - SBA Uplift
- ODF-4113: Enrichment Module Support Kafka Header Enrichment
- ODF-3825: Past bill cycle records doesn't flush immediately with reportAt configured
- ODF-4113: Enrichment Module Support Kafka Header Enrichment
- ODF-4372/SM-17186: Enrichment stage is failing when input record is null and it is not writing into the error topic
- ODF-4491/REQUEST-11860: ILB Port to ISBUS gap impacting topic name.
- ODF-4190: [SM-16545-PR] [Interceptor] Kafka Interceptor not working with auto.register.schema=false
- SM-15856: ODF Streamer Enrichment For Enum Not Populating Correctly
- ODF-3099: [Metadata - Streamer] Metadata Supporting Operational Lineage
- ODF-2917: Enrichment Module Supports For Large Reference Datasets
- ODF-4034: [Metadata - Streamer-Backward Compatibility] Metadata Supporting Operational Lineage
- ODF-3150: SBA uptick
- ODF-3100: [Session Aggregation] Module Enhancements
- ODF-4163: [SM-17031-PR] Optionally Streamer use schema file if schema id invalid
- ODF-4130: [REQUEST-11651] Ability for Time Window aggregation to happen on every 2nd Monday and 4th Monday or similar
- ODF-4142: [ODF-CVEs] Fix CVEs in odf-streamer:2.7.3 - SBA Uplift
- ODF-3956: Support Error Topic in Streaming Deduplication Stage


# Version: 2.7.2
Release date: 25th May, 2022
## Items:
- ODF-3609: Implement Flush Predicate Support for Session Aggregation
- ODF-3592: Bill Cycle Aggregation Supports 'ReportAt'

# Version: 2.7.1
Release date: 9th March, 2022
## Items:
- ODF-3192: ODF needs to expose client.rack property


# Version: 2.6.3 (GA)
Release date: 22nd Feb, 2022
## Items:
- ODF-2950: CGF streamer throwing exception if timeZone is not set in incoming records
- SM-16165: Error topic is not populated with error records when exception happens
- ODF-3216: Streamer - Deduplication with parameter of nested map type is failing
- SM-16079: ODF Streamers are crashing when one of the values inside a map is null
- ODF-2906: Standardize Streamer Avro Record Map Key Deserialization
- ODF-2826: SBA Uptick
- ODF-2950: CGF streamer throwing exception if timeZone is not set in incoming records
- ODF-3016: SBA Uptick
- SM-16165: Error topic is not populated with error records when exception happens
- SM-16079: ODF Streamers are crashing when one of the values inside a map is null

# Version: 2.6.2
Release date: 17th Dec, 2021
## Items:
- ODF-2422: Auditing and Reporting

# Version: 2.6.1
Release date: 28th Oct, 2021
## Items:
- ODF-2868: Improve session aggregation performance drop from investigation
- SM-15717: Streamers writing Duplicate Keys when time window is configured
- ODF-2907: support Avro Map Key class deserialization for hookpoint js

# Version: 2.6.0
Release date: 15th Oct, 2021
## Items:
- ODF-2416: Enhanced De-Duplication Module - Introduce Predicate
- SM-15717: Streamers writing Duplicate Keys when time window is configured

# Version: 2.5.1
Release date: 12th Sept, 2021
- ODF-2679: Streamer SASL_PLAIN Authentication Support

# Version: 2.5.0
Release date: 17th Sept, 2021
## Items:
- ODF-2442: SBA Uplift to v20.4.0 or higher
- REQUEST-11023: Aggregation eventTime Supports Seconds, Milliseconds, Microseconds and Nanoseconds if eventTimeFormat is not specified

# Version: 2.4.12
Release date: 21 Sept, 2021
## Items:
- REQUEST-11023: Aggregation eventTime Supports Seconds, Milliseconds, Microseconds and Nanoseconds if eventTimeFormat is not specified
- ODF-2696: Aggregation eventTime Supports Seconds, Milliseconds, Microseconds and Nanoseconds if eventTimeFormat is not specified

# Version: 2.4.10
Release date: 16 Aug, 2021
## Items:
- ODF-2442: SBA Uplift to v20.4.0 or higher (missed merge)

# Version: 2.4.9
Release date: 13 Aug, 2021
## Items:
- ODF-2378: Deduplication Stage is not consistently detecting duplicate records
- ODF-2381: Need Streamer to expose TLS configuration Parameters
- ODF-2385: File sequence check not working after roll over
- ODF-2387: ODF Needs to Support Basic Auth for Schema Registry Requests
- ODF-2441: [Streamer] Standardize errorTopic for missing Aggregation selectKeys
- ODF-2487: Reduce payload size in Audit reports
- ODF-2509: CGF | Getting ClassNotFoundException on deploying streamer with 2.4.6-SNAPSHOT image
- ODF-2572: ODF Streamer throws exception on  startup
- ODF-2495: Processing of CHF Fall Back Files
- ODF-2588: [SaskTel] ODF -  SaskTel ASN.1 Streamer  custom script example

# Version: 2.4.8
Release date: 26 Jul, 2021
## Items:
- ODF-2441: Standardize errorTopic for missing Aggregation selectKeys

# Version: 2.4.4
Release date: 
## Items:
- ODF-2475: Issue on enrichment regression test
- ODF-2476: Reprocessing stage using up kafka disk space and crashing kafka pods

# Version: 2.4.3
Release date: 28 June, 2021
## Items:
- ODF-2393: Map field not working in Streamer JSON to AVRO
- ODF-2145: Streamers are going in CrashLoop Back when one of the fields are having null value
- ODF-2380: File Sequence Checking: java.lang.NumberFormatException.forInputString(NumberFormatException.java:65)
- ODF-2433: Streamer throw NPE on Enum type literal value enrichment

# Version: 2.4.1
Release date: 9th June, 2021
## Items:
- ODF-1613: Re-processing Mediation Module
- ODF-1862: ODF Uplift SBA Platform (v11)
- ODF-2124: File Sequence Check
- ODF-2262: Emit Partial feature flush record out using event time as record timestamp 
- ODF-2311: Streamer should be resilient in the event of invalid/corrupt data
- ODF-2317: ODF Streamers are failing huge record size due to lot metrics appended
- ODF-2328: Enrichment - Align CHF-CDR with ASN.1 Schema Definition as per TS 32.298
- ODF-2145: Streamers are going in CrashLoop Back when one of the fields are having null value
- ODF-2187: Use compression in ODF kafka topics
- ODF-2309: [Dev] Streamer state store online migration
- ODF-2380: File Sequence Checking: java.lang.NumberFormatException.forInputString(NumberFormatException.java:65)
- ODF-2393: Map field not working in Streamer JSON to AVRO
- ODF-2376: Avro File Writing Exception : [Block size invalid or too large for this implementation
- ODF-2393: Map field not working in Streamer JSON to AVRO

# Version: 2.4.0-SNAPSHOT (Drop)
Release date: 21st April, 2021
## Items:
- ODF-2217: Discovered that Streamer needs an actual code update to pass interceptor config
- ODF-1622: [Dev] Aggregation Modules Supports State Deletion
- ODF-2069: Streamer Consumes from Multiple Input Topics
- ODF-2210: [Dev] Aggregation Modules Supports State Deletion - Window Aggregation
- ODF-2211: [Dev] State Deletion Based on Predicate
- ODF-2212: [Dev] Usage Record State Set Based on Purge Predicate
- ODF-2309: [Dev] Streamer state store online migration

# Version: 2.3.19
Release date: 10th Feb, 2020
## Items:
- ODF-1864: Add streams consumer configurations
- ODF-1978: fix UnsupportedOperationException (without store name)

# Version: 2.3.17
Release date: 10th Feb, 2020
## Items:
- ODF-1888: [Deployment] Configure and Deploy Streamer and Schema Registry

# Version: 2.2.6.3
Release date: 4th Jan, 2020
## Items:
- ODF-1697: CCS_CDR JSON Not able to traverse embedded Object for aggregation

# Version: 2.2.6
Release date: 18th Dec, 2020
## Items:
- ODF-1681: Streamer - Setting numStreamThreads to 6 causes streamer to crash
- ODF-1683: CCS_CDR JSON Object to Avro Schema conversion issue
- ODF-1697: CCS_CDR JSON Not able to traverse embedded Object for aggregation

# Version: 2.2.0
Release date: 8th Dec, 2020
## Items:
- ODF-1285: JSON to Avro Mediation Module
- ODF-1182:	Security when accessing cluster (Producer/Consumer)
- ODF-1482: SSL/TLS Verification on K8s (ODF-1182)
- ODF-1496: Streamer fail to take 0 as long
- ODF-1455: [SaskTel] Duplicate Entries generated in Sink Output file
- ODF-1483:	Extend SSL/TLS Security
- ODF-789:	Bill-Cycle Aligned Aggregation
- ODF-790:	Emitting Partial Aggregates
- ODF-1225: Re-Sequencing Mediation Module
- ODF-1576:	[SaskTel] Aggregation window skipped intermittently
- ODF-1385:	[Dev] Enrichment Mediation Module
- ODF-1545:	ODF - CHF Json to Avro Schema conversion issue.
- ODF-1546:	ODF - CCS Json to Avro Schema conversion issue.

# Version: 2.1.5
Release date: 5th Oct, 2020
## Items:
- ODF-1285: JSON to Avro Mediation Module (Fixes)

# Version: 2.1.3
Release date: 2nd Oct, 2020
## Items:
- ODF-1409: Streamer Installation (Using Helm charts) - Enhancement
- ODF-1392: Streamer failed with connection refused
- ODF-1285: JSON to Avro Mediation Module
- ODF-1173: Streamer Installation (Using Helm charts) - Containerization


# Version: 2.1.0
Release date: 4th Sep, 2020
## Items:
- ODF-1173: Streamer Installation (Using Helm charts) - Containerization
- 

# Version: 1.1.16
Release date: 1st Sep, 2020
## Items:
- ODF-1392: Streamer failed with connection refused

# Version: 1.1.15
Release date: 20th Aug, 2020
## Items:
- [ODF-SOAK] Streamer open file leaking

# Version: 1.1.10
Release date: 14th Aug, 2020
## Items:
- Sonarqube fixes


# Version: 1.1.8
Release date: 10th Aug, 2020
## Items:
- ODF-1300: [ODF-SOAK] Memory grow in soak test
- ODF-1295: [ODF-SOAK] Streamer open file leaking
- ODF-1195: ODF Streamer - Add optional replication factor configuration
- ODF-1283: Streamer stopped working in Production due to timeout issue
- ODF-1286: [Streamer] - Enable logging in json format


# Version: 1.1.3
Release date: 17th July, 2020
## Items:
- ODF-1049: Streamer configuration for using same field for different
aggregation functions
- ODF-1098: Session completion for records with multiple stop predicates
- ODF-1195: ODF Streamer - Add optional replication factor configuration
- ODF-1249: [SaskTel]  Streamers failed to process
with"org.apache.kafka.common.errors.RecordTooLargeException: The request
included a message larger than the max message size the server will accept."


# Version: 1.1
Release date: 10th June, 2020 - MVP 1.1
## Items: 
- ODF-995: [Functional Testing] ODF-968 Error Topic and Summary Level
- ODF-964: Streamer wall_clock Testing
- ODF-1053: [Functional Testing] ODF-1040 Validation failed records causing
streamer process becoming unusable state
- ODF-1063: Streamer output for window aggregation (wall clock) with system
time zone are in the wrong window
- ODF-1064: Streamer output for window aggregation (wall clock) with system
time zone does not work when flushInactivity enabled
- ODF-1035: Aggregated ouput is not generated when Streamer process restored
in middle if processing
- ODF-1040: Validation failed records causing streamer process becoming
unusable state
- ODF-963: Streamer output not consistent for same input data
- ODF-925: List of Backup Directories
- ODF-997: [Functional Test] Summary report with timeWindow aggregation using
eventTime [ODF-950]
- ODF-1028: Summary report to have Number as whole. No decimals
- ODF-1026: Streamer key mapper tests are failing
- ODF-1050: Sub-Aggregation key in Streamer configuration


# Version: 1.0.26
Release date: 2nd June, 2020 - 8th Beta
## Items:
- ODF-1035: Aggregated ouput is not generated when Streamer process restored
in middle if processing
- ODF-1040: Validation failed records causing streamer process becoming
unusable state
- ODF-963: Streamer output not consistent for same input data
- ODF-993: [Functional Testing] ODF-961 ValidationRouting
- ODF-995: [Functional Testing] ODF-968 Error Topic and Summary Level
- ODF-964: Streamer wall_clock Testing
- ODF-997: [Functional Test] Summary report with timeWindow aggregation using
eventTime [ODF-950]
- ODF-1026: Streamer key mapper tests are failing



# Version: 1.0.23
Release date: 22nd May, 2020 - 7th Beta
## Items:
- ODF-643: [PCC-ODF-009 Summary Report] Summary Report
- ODF-961: Consolidate Data Validation Errors and Parsing Errors into output
topic
- ODF-950: Summary report to generate on output when timeWindow aggreagation
using eventTime
- ODF-985: Sink connector needs to support tag WindowTimestamp
- ODF-968: Consolidate Data Validation Erorrs and Parsing Errors into error
output file



# Version: 1.0.20
Release date: 13th May, 2020 - 6th Beta
## Items:
- ODF-950: Summary report to generate on output when timeWindow aggreagation
using eventTime
- ODF-643: [PCC-ODF-009 Summary Report] Summary Report
- ODF-967: Peak offpeak functionality breaks with streamer version 1.0.13


# Version: 1.0.15
Release date: 6th May, 2020 - 5th Beta
## Items:
- ODF-725: Streamer output records not persisted based on window size
- ODF-865: Streamer eventTime needs to support string date format (YYYYMMDDHHMISS)
- ODF-583: Support TTL of ODF state in Kafka and the state store
- ODF-862: Summary Reports
- ODF-887: Stop predicate for Windowed aggregation
- ODF-769: Session closure for session based aggregation
- ODF-791: Handling out of sequence records for session based aggregation
- ODF-779: Streamer failure when endMs value is lower than startMs (window time)
- ODF-864: Performance Test - Production-Streamer stuck -Windowed aggregation
- ODF-813: Performance Test in Production
- ODF-814: Handling allowance and pay as you go aggregation in a single session
- ODF-888: Output for Single event sessions in session based aggregation
- ODF-778: record level errors is handled and redirect the records to error topic
- ODF-927: Added support for local system timezone for wall_clock aggregation
- ODF-928: Multiple output records return from defineReporter


# Version: 1.0.10
Release date: 22nd April, 2020 - 4th Beta
## Items:
ODF-581	[PCC-ODF-007 Output File] Support Javascript hook points for running aggregation and generation of the aggregation key
ODF-584 Support session based reporting of aggregated records based on session timeout or session complete
ODF-586 Support inline predicate for identifying start/stop events
ODF-588	[PCC-ODF-007 Output File] Support interval based reporting of aggregated records based on a configured interval
ODF-711 Streamer aggregation does not kick in for the latest timestamp/window
ODF-757 Session doesn't timeout when configured timeout reached	
ODF-758 Late session record aggregated with on-time records.
ODF-764 Handling out of sequence records for windowed aggregation
ODF-770 Duplicate window aggregated record
ODF-780 Streamer output for window aggregation are in the wrong window


# Version: 1.0.6
Release date: 10th April, 2020 - 3rd Beta Release
Description: Targetted to M1/SaskTel Solution Delivery Team
## Items: This release has bug fixes and functional testing
- ODF-780 - Streamer output for window aggregation are in the wrong window
- ODF-779 - Streamer failure when endMs value is lower than startMs (window time)
- ODF-778 - Streamer process fails and stops when record level errors are found


# Version: 1.0.5
Release date: 7th April, 2020 - 2nd Beta Release
Description: Targetted to M1/SaskTel Solution Delivery Team
## Items: This release has bug fixes and functional testing
- ODF-770 - Duplicate window aggregated record
- ODF-764 - Handling out of sequence records for windowed aggregation
- ODF-761 - No output for windowed aggregation after certain timestamp
- ODF-758 - Late session record aggregated with on-time records.
- ODF-757 - Session doesn't timeout when configured timeout reached
- ODF-737 - Ability to aggregate all numeric data types
- ODF-723 - Stream dedup issue
- ODF-711 - Streamer aggregation does not kick in for the latest timestamp/window
- ODF-710 - Streamer aggregation results do not get persisted for long


# Version: 1.0.4
Release date: 3rd April, 2020 - 1st Beta Release
Description: Targetted to M1 Solution Delivery Team
This release has stories that are implemented and functionally tested, except ODF-581
## Items: 
- ODF-527 - Extend the streamer microservice with stateless mediation javascript hook support
- ODF-588 - [PCC-ODF-007 Output File] Support interval based reporting of aggregated records based on a configured interval
- ODF-581 - [PCC-ODF-007 Output File] Support Javascript hook points for running aggregation and generation of the aggregation key
- ODF-641 - [PCC-ODF-002 Validation] Duplicate Record Check
- ODF-584 - Support session based reporting of aggregated records based on session timeout or session complete
- ODF-586 - Support inline predicate for identifying start/stop events
- ODF-520 - Create a skeleton streamer microservice
- ODF-524 - Extend the streamer microservice with schema support


# Version: 1.0.3
Release date: 6th March, 2020 - Alpha Release
Description: Targetted to M1 Solution Delivery Team
This release is quite similar to Pre-alpha, except below features are fully implemented
## Items: 
- ODF-633 - [PCC-ODF-007 Output File] FileStreamSink Connector 
- ODF-527 - Extend the streamer microservice with stateless mediation javascript hook support
- ODF-588 - [PCC-ODF-007 Output File] Support interval based reporting of aggregated records based on a configured interval


# Version: 1.0.2
Release date: 14th Feb, 2020 - Pre-alpha Release
Description: Targetted to SaskTel Solution Delivery Team
Since it is a Pre-alpha release, few stories are not fully functionally tested
## Items: 
- ODF-631 - High Level Architecture Rework
- ODF-634 - [PCC-ODF-001 Collection & PCC-ODF-002 Validation & PCC-ODF-003 Parsing] Kafka Connect Spooldir Source Connector
- ODF-520 - Create a skeleton streamer microservice
- ODF-524 - Extend the streamer microservice with schema support
- ODF-527 - Extend the streamer microservice with stateless mediation javascript hook support
- ODF-641 - [PCC-ODF-002 Validation] Duplicate Record Check
- ODF-581 - [PCC-ODF-007 Output File] Support Javascript hook points for running aggregation and generation of the aggregation key
- ODF-588 - [PCC-ODF-007 Output File] Support interval based reporting of aggregated records based on a configured interval

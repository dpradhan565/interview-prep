# Streamer Module

## Overview
Streamer module is part of Openet Data Fabric (ODF) which provides the following features among others:

* Aggregation
* Deduplication
* Enrichment
* File Sequence Check
* Re-processing
* Re-sequencing
* Custom

The current version is streamer 2.1.6 that is built upon SBA.

## Documentation
* [Change Log](documentation/changelog.md)
* User Documentation
  * [Streamer](documentation/udocs/streamer.md)
    * [Stage: Aggregation](documentation/udocs/stage_aggregation.md)
    * [Stage: Correlation](documentation/udocs/stage_correlation.md)
    * [Stage: Deduplication](documentation/udocs/stage_deduplication.md)
    * [Stage: Enrichment](documentation/udocs/stage_enrichment.md)
    * [Stage: File Sequence Check](documentation/udocs/stage_file_sequence_check.md)
    * [Stage: Mapping](documentation/udocs/stage_mapping.md)
    * [Stage: Re-processing](documentation/udocs/stage_reprocess.md)
    * [Stage: Re-sequencing](documentation/udocs/stage_resequencing.md)
    * [Stage: Route](documentation/udocs/stage_route.md)
    * [Stage: Validation](documentation/udocs/stage_validation.md)
    * [Stage: Custom](documentation/udocs/stage_custom.md)
    * [Hookpoints](documentation/udocs/streamer_hookpoints.md)
  * [Streamer Configuration](documentation/udocs/streamer_config.md)
  
  
* Developer Documentation
  * [Testing Streamer](documentation/devel/testing.md)

## Branching strategy
Streamer module, uses release based branching strategy. 
When fixing a defect or doing a rollback of feature the appropriate branches should be used
  
* master branch - for any new feature that is part of the next release
* release/2.x.x - for any bug fixes/cve fixes/feature roll downs for release 24.03 and below 
* release/24.06 - for any bug fixes/cve fixes/feature roll downs for release 24.06

Release branches will have release qualifiers affixed to them. Example for release/24.06: 

* Release versions: 3.0.20-2406
* Snapshots: 3.0.21-2406-SNAPSHOT

This is to avoid conflict with other releases/master branches.

**Note: Any bug fixes should be merged into all the branches above**

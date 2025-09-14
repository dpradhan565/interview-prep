Version: 2

# Jenkins CICD

The files in this `jenkins` directory, located under the root directory of each repository, are for the use within the Openet Jenkins CICD architecture.

This directory contains the following files:

| Filename             | Description                                                                  |
|----------------------|------------------------------------------------------------------------------|
| Jenkinsfile.groovy   | The entry and configuration file of the SBA Generic Pipeline.                  |
| ReleaseConfig.yaml   | Using by the SBA Generic Pipeline to determine if a repo needs to be released. |
| bc-<branchName>.yaml | The branch config file from each branch.                                     |

If using an alternative CICD architecture, simply remove this directory.

## Branch config file

The branch config is a YAML file, prefixed by `bc-`, following by the normalized branch name, which gives the pattern of `bc-<branchName>.yaml`.

In the SBA Generic Pipeline, the branch config file is mandatory when building on the non-master branch.
It supports the multi-branch build, and manages the artifact and dependency versions on development and release branches.

The generic pipeline is the pipeline in JIM, and its referenced as such in the rest of the docs.
The SBA build and release pipeline is the other pipeline that allows multiple builds to be executed in order.

The branch config is using to update the POM version qualifier and dependencies version qualifiers (if set) during branch builds on jenkins.
This ensures no branches overwrite artifacts built on master or release branches. It also allows for PRs to be directly merged to master without any changes i.e. POM file updates to remove qualifiers before merge.
This file is ignored on master. If creating a release branch, set the releaseBranch field to true. On a release branch the version qualifiers are ignored but the branch name must be correct.
More info can be found in the developers guide here - https://bitbucket.openet.com/projects/EIT/repos/jenkins-integration-module/browse

### Branch config generation

There are two ways to create the branch config.

#### Auto generation via SBA Generic Pipeline
When building a non-master branch, the generic pipeline creates the branch config file automatically if it is not exist.

#### Manual generation via `createBranchConfig.sh`
User also can create the branch config manually using the provided script as following. 

1. Clone via (command below clone `v1.0.0`, do check the latest version available in the `infrastructure-support-module` repository to access the latest utility scripts.)
   > git clone --depth 1 --branch v1.0.0 ssh://git@bitbucket.openet.com:7999/eit/infrastructure-support-module.git ${HOME}/infrastructure-support-module
2. Export the PATH to use the script anywhere in the repo, append the following line to the `~/.bashrc` to make the scripts available in every session.
   > export PATH=${PATH}:${HOME}/infrastructure-support-module/scripts
3. Navigate to the project repository, which has the branch created, then triggers `createBranchConfig.sh`.

#### versionQualifier extraction

* If the `versionQualifier` is not configured in the branch config, the build on jenkins will attempt to extract the version qualifier from the branch name and set the `versionQualifier` fields.
* If this happens the "Validate Config" stage in the pipeline will show as unstable to indicate to the user a change has been automatically made during the build. The overall build will be successful.
* If the `versionQualifier` cannot be automatically extracted from the branch name, this file will not be updated and the build will fail. You will need to manually update this file and re-build.

## README.md versioning

The first line of this file is **reserved** for versioning purpose. **Do not remove** or change the line manually.
This README.md will be updated automatically with the latest version in the SBA Generic Pipeline build when applicable.

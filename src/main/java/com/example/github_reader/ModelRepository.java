package com.example.github_reader;

import java.util.List;

record ModelRepository(String repositoryName, String ownerLogin, List<ModelBranch> branches) {
}

package com.example.github_reader;

import java.util.List;

record DtoRepository(String repositoryName, String ownerLogin, List<DtoBranch> branches) {

}

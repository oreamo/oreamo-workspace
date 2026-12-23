package com.oreamo.file;

import java.util.List;

import com.oreamo.file.model.FileGroup;
import com.oreamo.file.model.FileInfo;
import com.oreamo.file.model.FilesSearch;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FileExternalService {

    private final FileRepository fileRepository;

    @Transactional(readOnly = true)
    public FileGroup getFileGroup(FilesSearch filesSearch) {
        List<FileInfo> fileInfos = fileRepository.selectFiles(filesSearch);
        return FileGroup.ofFileInfos(filesSearch.getFileGroupId(), fileInfos);
    }
}

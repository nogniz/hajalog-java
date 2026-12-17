package hajalog.storage;

import hajalog.model.*;
import hajalog.model.types.DefectFactory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** DefectRecord ↔ RecordData 변환 */
final class RecordMapper {

    private RecordMapper() {}

    static RecordData toData(DefectRecord r) {
        Defect d = r.getDefect();
        RecordData data = new RecordData();
        data.id = r.getId();
        data.type = d.getType().name();
        data.place = d.getPlace() == null ? null : d.getPlace().name();
        data.foundDate = d.getFoundDate() == null ? null : d.getFoundDate().toString();
        data.createdDate = r.getCreatedDate().toString();
        data.status = r.getStatus().name();
        data.memo = r.getMemo();
        data.answers.putAll(d.getAnswers().asMap());
        data.photos.putAll(r.getPhotos());
        for (FollowUp f : r.getFollowUps()) {
            RecordData.FollowUpData fd = new RecordData.FollowUpData();
            fd.date = f.getDate().toString();
            fd.kind = f.getKind().name();
            fd.memo = f.getMemo();
            fd.photos.addAll(f.getPhotoPaths());
            data.followUps.add(fd);
        }
        return data;
    }

    /** 저장된 값이 잘못돼 있으면 IllegalArgumentException (enum 이름·날짜 형식 오류) */
    static DefectRecord fromData(RecordData data) {
        if (data.id == null || data.type == null || data.createdDate == null) {
            throw new IllegalArgumentException("필수 값이 없는 기록 파일입니다.");
        }
        Defect d = DefectFactory.create(DefectType.valueOf(data.type));
        if (data.place != null) d.setPlace(Place.valueOf(data.place));
        if (data.foundDate != null) d.setFoundDate(LocalDate.parse(data.foundDate));
        if (data.answers != null) data.answers.forEach((q, values) -> d.getAnswers().set(q, values));

        List<FollowUp> followUps = new ArrayList<>();
        if (data.followUps != null) {
            for (RecordData.FollowUpData fd : data.followUps) {
                FollowUp f = new FollowUp(LocalDate.parse(fd.date), FollowUpKind.valueOf(fd.kind), fd.memo);
                if (fd.photos != null) fd.photos.forEach(f::addPhoto);
                followUps.add(f);
            }
        }
        Status status = data.status == null ? Status.RECORDED : Status.valueOf(data.status);
        return DefectRecord.restore(data.id, d, LocalDate.parse(data.createdDate), status,
                data.memo, data.photos, followUps);
    }
}

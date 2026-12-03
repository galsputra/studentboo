<?php
    header("Access-Control-Allow-Origin: *");
    header("Content-Type: application/json; charset=utf-8");
    include "koneksi.php";

    if (isset($_POST['course_id'])) {
        $course_id = (int) $_POST['course_id'];

        try {
            $stmt0 = $c->prepare("SELECT id FROM courses WHERE id = ?");
            $stmt0->bind_param("i", $course_id);
            $stmt0->execute();
            $result0 = $stmt0->get_result();
            if ($result0->num_rows == 0) {
                echo json_encode(array("result" => "ERROR", "message" => "Matkul tidak ditemukan"));
                die();
            }

            $stmt1 = $c->prepare("SELECT id, nama, bobot FROM grade_groups
                                  WHERE course_id = ? ORDER BY id");
            $stmt1->bind_param("i", $course_id);
            $stmt1->execute();
            $result1 = $stmt1->get_result();
            $groups = array();
            while ($row = $result1->fetch_assoc()) {
                $groups[] = array(
                    "id"    => (int) $row['id'],
                    "nama"  => $row['nama'],
                    "bobot" => (int) $row['bobot']
                );
            }

            $stmt2 = $c->prepare("SELECT id, group_id, nama, tipe, bobot, jumlah_item
                                  FROM components
                                  WHERE course_id = ? ORDER BY group_id, id");
            $stmt2->bind_param("i", $course_id);
            $stmt2->execute();
            $result2 = $stmt2->get_result();
            $components = array();
            while ($row = $result2->fetch_assoc()) {
                $components[] = array(
                    "id"          => (int) $row['id'],
                    "group_id"    => (int) $row['group_id'],
                    "nama"        => $row['nama'],
                    "tipe"        => $row['tipe'],
                    "bobot"       => (int) $row['bobot'],
                    "jumlah_item" => (int) $row['jumlah_item']
                );
            }

            $stmt3 = $c->prepare("SELECT i.id, i.component_id, i.judul, i.urutan, i.nilai,
                                         i.deadline, i.materi, i.link, i.selesai
                                  FROM items AS i
                                  JOIN components AS k ON i.component_id = k.id
                                  WHERE i.course_id = ?
                                  ORDER BY k.group_id, k.id, i.urutan");
            $stmt3->bind_param("i", $course_id);
            $stmt3->execute();
            $result3 = $stmt3->get_result();
            $items = array();
            while ($row = $result3->fetch_assoc()) {
                $nilai = null;
                if ($row['nilai'] !== null) {
                    $nilai = (float) $row['nilai'];
                }
                $items[] = array(
                    "id"           => (int) $row['id'],
                    "component_id" => (int) $row['component_id'],
                    "judul"        => $row['judul'],
                    "urutan"       => (int) $row['urutan'],
                    "nilai"        => $nilai,
                    "deadline"     => $row['deadline'],   
                    "materi"       => $row['materi'],
                    "link"         => $row['link'],
                    "selesai"      => (int) $row['selesai']
                );
            }

            echo json_encode(array(
                "result"     => "SUCCESS",
                "groups"     => $groups,
                "components" => $components,
                "items"      => $items
            ));

        } catch (Exception $e) {
            echo json_encode(array("result" => "ERROR", "message" => "Gagal mengambil struktur nilai"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "course_id wajib dikirim"));
    }
?>
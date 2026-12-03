<?php
    header("Access-Control-Allow-Origin: *");
    header("Content-Type: application/json; charset=utf-8");
    include "koneksi.php";

    if (isset($_POST['user_id'])) {
        $user_id = (int) $_POST['user_id'];

        $course_id = 0;
        if (isset($_POST['course_id'])) {
            $course_id = (int) $_POST['course_id'];
        }

        $tipe = "";
        if (isset($_POST['tipe'])) {
            $tipe = trim($_POST['tipe']);
        }

        $hide_done = 0;
        if (isset($_POST['hide_done'])) {
            $hide_done = (int) $_POST['hide_done'];
        }

        $limit = 0;
        if (isset($_POST['limit'])) {
            $limit = (int) $_POST['limit'];
        }

        $tipeValid = array("tugas", "quiz", "ujian", "project", "lainnya");
        if ($tipe !== "" && !in_array($tipe, $tipeValid)) {
            echo json_encode(array("result" => "ERROR", "message" => "Tipe tidak valid"));
            die();
        }

        try {
            $sql = "SELECT i.id AS item_id, i.judul, k.tipe, i.course_id,
                           c.nama AS course_nama, i.deadline, i.materi, i.link,
                           i.selesai, i.nilai
                    FROM items AS i
                    JOIN components AS k ON i.component_id = k.id
                    JOIN courses AS c ON i.course_id = c.id
                    WHERE c.user_id = ? AND i.deadline IS NOT NULL";

            $types  = "i";
            $values = array($user_id);

            if ($hide_done == 1) {
                $sql .= " AND i.selesai = 0 AND i.nilai IS NULL";
            }

            if ($tipe !== "") {
                $sql .= " AND k.tipe = ?";
                $types .= "s";
                $values[] = $tipe;
            }

            if ($course_id != 0) {
                $sql .= " AND i.course_id = ?";
                $types .= "i";
                $values[] = $course_id;
            }

            $sql .= " ORDER BY i.deadline ASC, i.id ASC";

            if ($limit > 0) {
                $sql .= " LIMIT ?";
                $types .= "i";
                $values[] = $limit;
            }

            $stmt = $c->prepare($sql);
            $stmt->bind_param($types, ...$values);
            $stmt->execute();
            $result = $stmt->get_result();

            $array = array();
            while ($row = $result->fetch_assoc()) {
                $nilai = null;
                if ($row['nilai'] !== null) {
                    $nilai = (float) $row['nilai'];
                }

                $array[] = array(
                    "item_id"     => (int) $row['item_id'],
                    "judul"       => $row['judul'],
                    "tipe"        => $row['tipe'],
                    "course_id"   => (int) $row['course_id'],
                    "course_nama" => $row['course_nama'],
                    "deadline"    => $row['deadline'],
                    "materi"      => $row['materi'],
                    "link"        => $row['link'],
                    "selesai"     => (int) $row['selesai'],
                    "nilai"       => $nilai
                );
            }
            echo json_encode(array('result' => 'SUCCESS', 'data' => $array));

        } catch (Exception $e) {
            echo json_encode(array("result" => "ERROR", "message" => "Gagal mengambil data deadline"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "user_id wajib dikirim"));
    }
?>
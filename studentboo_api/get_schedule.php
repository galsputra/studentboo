<?php
    header("Access-Control-Allow-Origin: *");
    header("Content-Type: application/json; charset=utf-8");
    include "koneksi.php";

    if (isset($_POST['user_id'])) {
        $user_id = (int) $_POST['user_id'];

        $hari = 0;
        if (isset($_POST['hari'])) {
            $hari = (int) $_POST['hari'];
        }

        if ($hari < 0 || $hari > 7) {
            echo json_encode(array("result" => "ERROR", "message" => "Hari harus 0 sampai 7"));
            die();
        }

        try {
            $sql = "SELECT s.id, s.course_id, c.nama AS course_nama, s.hari,
                           s.jam_mulai, s.jam_selesai, s.ruang, s.link
                    FROM schedules AS s
                    JOIN courses AS c ON s.course_id = c.id
                    WHERE s.user_id = ?";

            if ($hari != 0) {
                $sql .= " AND s.hari = ? ORDER BY s.hari, s.jam_mulai";
                $stmt = $c->prepare($sql);
                $stmt->bind_param("ii", $user_id, $hari);
            } else {
                $sql .= " ORDER BY s.hari, s.jam_mulai";
                $stmt = $c->prepare($sql);
                $stmt->bind_param("i", $user_id);
            }
            $stmt->execute();
            $result = $stmt->get_result();

            $array = array();
            while ($row = $result->fetch_assoc()) {
                $array[] = array(
                    "id"          => (int) $row['id'],
                    "course_id"   => (int) $row['course_id'],
                    "course_nama" => $row['course_nama'],
                    "hari"        => (int) $row['hari'],
                    "jam_mulai"   => $row['jam_mulai'],
                    "jam_selesai" => $row['jam_selesai'],
                    "ruang"       => $row['ruang'],
                    "link"        => $row['link']
                );
            }
            echo json_encode(array('result' => 'SUCCESS', 'data' => $array));

        } catch (Exception $e) {
            echo json_encode(array("result" => "ERROR", "message" => "Gagal mengambil jadwal"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "user_id wajib dikirim"));
    }
?>
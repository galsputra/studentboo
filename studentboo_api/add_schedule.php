<?php
    header("Access-Control-Allow-Origin: *");
    header("Content-Type: application/json; charset=utf-8");
    include "koneksi.php";

    if (isset($_POST['user_id']) && isset($_POST['course_id']) && isset($_POST['hari'])
        && isset($_POST['jam_mulai']) && isset($_POST['jam_selesai'])
        && isset($_POST['ruang']) && isset($_POST['link'])) {

        $user_id     = (int) $_POST['user_id'];
        $course_id   = (int) $_POST['course_id'];
        $hari        = (int) $_POST['hari'];
        $jam_mulai   = trim($_POST['jam_mulai']);
        $jam_selesai = trim($_POST['jam_selesai']);

        $ruang = null;
        if (trim($_POST['ruang']) !== "") {
            $ruang = trim($_POST['ruang']);
        }

        $link = null;
        if (trim($_POST['link']) !== "") {
            $link = trim($_POST['link']);
        }

        if ($course_id <= 0) {
            echo json_encode(array("result" => "ERROR", "message" => "Matkul wajib dipilih"));
            die();
        }
        if ($hari < 1 || $hari > 7) {
            echo json_encode(array("result" => "ERROR", "message" => "Hari harus 1 sampai 7"));
            die();
        }
        if (!preg_match('/^\d{2}:\d{2}:\d{2}$/', $jam_mulai) || !preg_match('/^\d{2}:\d{2}:\d{2}$/', $jam_selesai)) {
            echo json_encode(array("result" => "ERROR", "message" => "Format jam harus HH:mm:ss"));
            die();
        }
        if ($jam_selesai <= $jam_mulai) {
            echo json_encode(array("result" => "ERROR", "message" => "Jam selesai harus lebih besar dari jam mulai"));
            die();
        }

        try {
            $stmt0 = $c->prepare("SELECT id FROM courses WHERE id = ? AND user_id = ?");
            $stmt0->bind_param("ii", $course_id, $user_id);
            $stmt0->execute();
            $result0 = $stmt0->get_result();
            if ($result0->num_rows == 0) {
                echo json_encode(array("result" => "ERROR", "message" => "Matkul tidak ditemukan"));
                die();
            }

            $sql  = "INSERT INTO schedules(user_id, course_id, hari, jam_mulai, jam_selesai, ruang, link)
                     VALUES(?, ?, ?, ?, ?, ?, ?)";
            $stmt = $c->prepare($sql);
            $stmt->bind_param("iiissss", $user_id, $course_id, $hari, $jam_mulai, $jam_selesai, $ruang, $link);
            $stmt->execute();

            echo json_encode(array("result" => "SUCCESS"));

        } catch (Exception $e) {
            echo json_encode(array("result" => "ERROR", "message" => "Gagal menambah jadwal"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "Parameter jadwal belum lengkap"));
    }
?>
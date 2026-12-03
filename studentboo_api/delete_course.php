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

            $sql  = "DELETE FROM courses WHERE id = ?";
            $stmt = $c->prepare($sql);
            $stmt->bind_param("i", $course_id);
            $stmt->execute();

            echo json_encode(array("result" => "SUCCESS"));

        } catch (Exception $e) {
            echo json_encode(array("result" => "ERROR", "message" => "Gagal menghapus matkul"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "course_id wajib dikirim"));
    }
?>